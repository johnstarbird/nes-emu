package com.jsb.nes.ppu;

import com.jsb.nes.ppu.Oam.SpriteAttributes;
import com.jsb.nes.ppu.register.PpuMask;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.Arrays;

import static com.jsb.nes.ppu.PpuConstants.LAST_VISIBLE_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.PRIORITY_FLAG;
import static com.jsb.nes.ppu.PpuConstants.SPRITE0_FLAG;
import static com.jsb.nes.ppu.PpuConstants.SPRITE_8x16_HEIGHT;
import static com.jsb.nes.ppu.PpuConstants.SPRITE_8x8_HEIGHT;
import static com.jsb.nes.ppu.PpuConstants.SPRITE_FLAG;
import static com.jsb.nes.ppu.PpuConstants.TILE_HEIGHT;
import static com.jsb.nes.ppu.PpuConstants.TILE_WIDTH;
import static com.jsb.nes.ppu.PpuConstants.VISIBLE_SCREEN_WIDTH;

@Singleton
public class PpuSpriteRenderer {
    private final SpriteSorter spriteSorter;
    private final PpuRegisters ppuRegisters;
    private final PpuRenderHelper renderHelper;

    private boolean is8x8;
    private int patternTableId;

    @Inject
    public PpuSpriteRenderer(SpriteSorter spriteSorter, PpuRegisters ppuRegisters, PpuRenderHelper renderHelper) {
        this.spriteSorter = spriteSorter;
        this.ppuRegisters = ppuRegisters;
        this.renderHelper = renderHelper;
    }

    public void initFrame() {
        is8x8 = ppuRegisters.getPpuCtrl().getSpriteSize() == 0;
        patternTableId = ppuRegisters.getPpuCtrl().getSpritePatternTableId();
        spriteSorter.evaluate(is8x8);
    }

    public void renderScanline(PpuContext context) {
        Arrays.fill(context.spriteScanline, 0);
        final PpuMask ppuMask = ppuRegisters.getPpuMask();
        if (!ppuMask.isSpriteRenderingEnabled()) {
            return;
        }

        SpriteAttributes[] sprites = spriteSorter.getSprites(context.currentScanline);
        for (SpriteAttributes sprite: sprites) {    // Sprites are listed in reverse id order
            writeSpriteToLine(context, sprite);
        }

        if (!ppuMask.isSpriteLeft8Shown()) {
            Arrays.fill(context.spriteScanline, 0, 8, context.spritePalette[0][0]);
        }
    }

    private void writeSpriteToLine(PpuContext context, SpriteAttributes sprite) {
        int flags = SPRITE_FLAG
                | (sprite.isSprite0() ? SPRITE0_FLAG : 0)
                | (sprite.isPriority() ? PRIORITY_FLAG : 0);
        int tileBankId = is8x8 ? patternTableId : sprite.getTileBankId();
        int tileId = is8x8 ? sprite.get8x8TileId() : sprite.get8x16TileId();
        int tileLineNum = getTileLine(sprite, context.currentScanline);
        if (tileLineNum >= TILE_HEIGHT) {   // Only for 8x16
            tileId++;
            tileLineNum -= TILE_HEIGHT;
        }

        int[] colorMap = renderHelper.getTileColorMapping(tileBankId, tileId, tileLineNum);
        int startX = sprite.getXPosition();
        boolean flipX = sprite.isFlipHorizontal();
        int paletteId = sprite.getPaletteId();
        for (int i = 0; i < TILE_WIDTH; i++) {
            int lineIndex = startX + i;
            if (lineIndex >= VISIBLE_SCREEN_WIDTH) {
                break;
            }
            int pixelIndex = flipX ? TILE_WIDTH - 1 - i : i;

            // We only want to overwrite lower-priority sprites with non-background pixels.  So only
            // write background pixels if the pixel hasn't been written yet.
            if (colorMap[pixelIndex] != 0 || (context.spriteScanline[lineIndex] & SPRITE_FLAG) != SPRITE_FLAG) {
                context.spriteScanline[lineIndex] = context.spritePalette[paletteId][colorMap[pixelIndex]] | flags;
            }
        }
    }

    private int getTileLine(SpriteAttributes sprite, int scanline) {
        int tileLineNum = scanline - (sprite.getYPosition() + 1);   // For sprite scanline delay
        if (sprite.isFlipVertical()) {
            tileLineNum = (is8x8 ? SPRITE_8x8_HEIGHT : SPRITE_8x16_HEIGHT) - tileLineNum - 1;
        }
        return tileLineNum;
    }
}
