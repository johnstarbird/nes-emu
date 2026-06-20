package com.jsb.nes.ppu;

import com.jsb.nes.ppu.register.PpuMask;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static com.jsb.nes.ppu.MasterPalette.*;
import static com.jsb.nes.ppu.PpuConstants.*;
import static com.jsb.nes.ppu.PpuMemory.BACKGROUND_PALETTE_START;
import static com.jsb.nes.ppu.PpuMemory.SPRITE_PALETTE_START;

/**
 * Helper methods for rendering.  The idea is to set up the palettes only once per frame, and to
 * set up each row of the nametable once for each eight scanlines.  Of course, if anything changes
 * during HBlank, the methods can be called again to adjust.
 */
@Singleton
public class PpuRenderHelper {
    private static int instanceCount = 0;

    private static final int LOW_PLANE_MASK = 0b0000_0001;
    private static final int HIGH_PLANE_MASK = 0b0000_0010;

    public final PpuRegisters registers;
    public final PpuMemory ppuMemory;

    @Inject
    public PpuRenderHelper(PpuRegisters registers, PpuMemory ppuMemory) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.registers = registers;
        this.ppuMemory = ppuMemory;
    }

    /**
     * Initialize the context at the start of a new frame
     * @param context Context to initialize
     */
    public void newFrame(PpuContext context) {
        context.currentScanline = 0;
        context.currentFrame++;
        context.currentFrameDot = (context.currentFrame & 1) == 0 ? 1 : 0;  // Skip first dot on even frames;
        context.currentScanlineDot = context.currentFrameDot;
        initNewScanline(context);
    }

    /**
     * Initialize a new scanline.  This is done at the start of the frame, or whenever something meaningful
     * changes during HBlank.
     * @param context Context to initialize
     */
    public void initNewScanline(PpuContext context) {
        context.currentNameTableId = registers.getPpuCtrl().getBaseNametableId();
        loadPalettes(context);
    }

    /**
     * We've been using the alpha channel for each pixel as flag data form intermediate
     * processing.  Merge the background and sprite scanlines using the flags as a guide,
     * then set the channel to max alpha for display.
     * @param context PPU context.
     */
    public void finalizeScanline(PpuContext context) {
        boolean sprite0Hit = false;
        for (int i = 0; i < VISIBLE_SCREEN_WIDTH; i++) {
            int backgroundColor = context.backgroundScanline[i];
            int spriteColor = context.spriteScanline[i];
            int finalColor = backgroundColor;

            // Default is background.  Sprite overrides, unless it is backdrop or priority 1.
            if ((spriteColor & SPRITE_FLAG) == SPRITE_FLAG
                    && (spriteColor & BACKDROP_FLAG) != BACKDROP_FLAG
                    && (spriteColor & PRIORITY_FLAG) != PRIORITY_FLAG) {
                finalColor = spriteColor;
            }

            // Set the sprite0 hit flag if pixel is sprite0, and both background and sprite are visible.
            if ((spriteColor & (SPRITE0_FLAG | BACKDROP_FLAG)) == SPRITE0_FLAG
                    && (backgroundColor & BACKDROP_FLAG) != BACKDROP_FLAG) {
                sprite0Hit = true;
            }

            context.scanlineOutput[i] = finalColor | FULL_ALPHA;
            if (sprite0Hit) {
                registers.getPpuStatus().setSprite0Hit(true);
            }
        }
    }

    /**
     * Load the background and sprite palette tables into the context.  All palette 0 entries are
     * set to the backdrop color, and have the backdrop flag set.
     * @param context The context in which to load the palettes.
     */
    public void loadPalettes(PpuContext context) {
        PpuMask ppuMask = registers.getPpuMask();
        int emphasis = ppuMask.getColorEmphasis();
        int[] paletteSource = ppuMask.isGrayscale() ? GRAYSCALE_PALETTE[emphasis] : MASTER_PALETTE[emphasis];
        int backdropIndex = ppuMemory.read(BACKGROUND_PALETTE_START);
        int backdropColor = paletteSource[backdropIndex] | BACKDROP_FLAG;
        context.backgroundPalette = createPaletteTable(BACKGROUND_PALETTE_START, backdropColor, paletteSource);
        context.spritePalette = createPaletteTable(SPRITE_PALETTE_START, backdropColor, paletteSource);
    }

    private int[][] createPaletteTable(int startAddress, int backdropColor, int[] paletteSource) {
        int[][] result = new int[NUM_PALETTES][PALETTE_SIZE];
        for (int i = 0; i < NUM_PALETTES; i++) {
            result[i][0] = backdropColor;
            for (int j = 1; j < PALETTE_SIZE; j++) {
                int colorIndex = ppuMemory.read(startAddress + (i * PALETTE_SIZE) + j);
                result[i][j] = paletteSource[colorIndex];
            }
        }
        return result;
    }

    /**
     * Get the byte to palette to color mappings for a single row of a tile.
     * @param patternTableId Pattern table ID, 0 or 1.  Indicated by the appropriate bit in PPUCTRL.
     * @param tileNum Tile number within the pattern table
     * @param lineNum Line number (0-7) within the tile
     * @return Array of two-bit color mappings for the tile
     */
    public int[] getTileColorMapping(int patternTableId, int tileNum, int lineNum) {
        // Peel off the bits from each plane at the low end of the plane value and stick them together.
        // Since the high plane corresponds to the higher bit of the result, shift it one bit left.
        int tableStart = patternTableId == 0 ? PPU_PATTERN_TABLE_START : PPU_PATTERN_TABLE_2_START;
        int baseAddr = tableStart + (tileNum * TILE_BYTES) + lineNum;
        int lowPlane = ppuMemory.read(baseAddr);
        int highPlane = ppuMemory.read(baseAddr + TILE_HEIGHT) << 1;

        int[] result = new int[TILE_WIDTH];
        for (int i = TILE_WIDTH - 1; i >= 0; i--) {     // More significant bits are further left
            result[i] = (highPlane & HIGH_PLANE_MASK) | (lowPlane & LOW_PLANE_MASK);
            highPlane >>= 1;
            lowPlane >>= 1;
        }

        return result;
    }
}
