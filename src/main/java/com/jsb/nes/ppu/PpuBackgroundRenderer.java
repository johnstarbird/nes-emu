package com.jsb.nes.ppu;

import jakarta.inject.Inject;

import static com.jsb.nes.ppu.PpuConstants.LAST_VISIBLE_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.SCREEN_WIDTH_IN_TILES;
import static com.jsb.nes.ppu.PpuConstants.TILE_HEIGHT;
import static com.jsb.nes.ppu.PpuConstants.TILE_WIDTH;

public class PpuBackgroundRenderer {
    private static int instanceCount = 0;

    private final PpuRegisters ppuRegisters;
    private final PpuBackgroundRenderHelper backgroundRenderHelper;
    private final PpuRenderHelper renderHelper;

    @Inject
    public PpuBackgroundRenderer(PpuRegisters ppuRegisters, PpuBackgroundRenderHelper backgroundRenderHelper, PpuRenderHelper renderHelper) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.ppuRegisters = ppuRegisters;
        this.backgroundRenderHelper = backgroundRenderHelper;
        this.renderHelper = renderHelper;
    }

    /**
     * Initialize a new scanline.  This is done at the start of the frame, or whenever something meaningful
     * changes during HBlank.
     * @param context Context to initialize
     */
    public void initNextScanline(PpuContext context) {
        int startAddress = backgroundRenderHelper.getNameTableScanlineStartAddress(context);
        backgroundRenderHelper.loadTileInfoForRow(context, startAddress);
    }

    public void renderScanline(PpuContext context) {
        if (context.currentScanline > LAST_VISIBLE_SCANLINE) {
            return;
        }

        if (context.currentScanline % 8 == 0) {
            initNextScanline(context);
        }
        int patternTableId = ppuRegisters.getPpuCtrl().getBackgroundPatternTableId();
        int tileRow = rowInTile(context.currentScanline, 0);    // TODO:  Add scrolling later
        int pixel = 0;
        for (int i = 0; i < SCREEN_WIDTH_IN_TILES; i++) {
            int[] colorMap = renderHelper.getTileColorMapping(patternTableId, context.backgroundTileIds[i], tileRow);
            int paletteId = context.backgroundPaletteIds[i];
            for (int j = 0; j < TILE_WIDTH; j++) {
                context.backgroundScanline[pixel++] = context.backgroundPalette[paletteId][colorMap[j]];
            }
        }
    }

    private int rowInTile(int scanline, int yScroll) {
        return (scanline + yScroll) % TILE_HEIGHT;
    }

}
