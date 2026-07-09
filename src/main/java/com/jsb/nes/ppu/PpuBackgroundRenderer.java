package com.jsb.nes.ppu;

import com.jsb.nes.ppu.register.internal.Loopy;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static com.jsb.nes.ppu.PpuConstants.LAST_VISIBLE_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.SCREEN_WIDTH_IN_TILES;
import static com.jsb.nes.ppu.PpuConstants.TILE_WIDTH;
import static com.jsb.nes.ppu.PpuConstants.VISIBLE_SCREEN_WIDTH;

@Singleton
public class PpuBackgroundRenderer {
    private final PpuRegisters ppuRegisters;
    private final PpuBackgroundRenderHelper backgroundRenderHelper;
    private final PpuRenderHelper renderHelper;
    private final Loopy loopyRegister;

    @Inject
    public PpuBackgroundRenderer(PpuRegisters ppuRegisters, PpuBackgroundRenderHelper backgroundRenderHelper,
                                 PpuRenderHelper renderHelper, Loopy loopyRegister) {
        this.ppuRegisters = ppuRegisters;
        this.backgroundRenderHelper = backgroundRenderHelper;
        this.renderHelper = renderHelper;
        this.loopyRegister = loopyRegister;
    }

    /**
     * Initialize a new scanline.  This is done at the start of the frame, or whenever something meaningful
     * changes during HBlank.
     * @param context Context to initialize
     */
    public void initNextScanline(PpuContext context) {
        backgroundRenderHelper.loadTileInfoForRow(context);
    }

    public void renderScanline(PpuContext context) {
        if (context.currentScanline > LAST_VISIBLE_SCANLINE) {
            return;
        }

        if (context.currentScanline == 0 || loopyRegister.getFineY() == 0) {
            initNextScanline(context);
        }

        int patternTableId = ppuRegisters.getPpuCtrl().getBackgroundPatternTableId();
        int tileRow = loopyRegister.getFineY();   // i.e. row within the tile
        int pixel = -loopyRegister.getFineX();
        for (int i = 0; i <= SCREEN_WIDTH_IN_TILES; i++) {
            int[] colorMap = renderHelper.getTileColorMapping(patternTableId, context.backgroundTileIds[i], tileRow);
            int paletteId = context.backgroundPaletteIds[i];
            for (int j = 0; j < TILE_WIDTH; j++) {
                if (pixel >= 0 && pixel < VISIBLE_SCREEN_WIDTH) {
                    context.backgroundScanline[pixel] = context.backgroundPalette[paletteId][colorMap[j]];
                }
                pixel++;
            }
        }

//        int patternTableId = ppuRegisters.getPpuCtrl().getBackgroundPatternTableId();
//        int tileRow = loopyRegister.getFineY();   // i.e. row within the tile
//        int pixel = 0;
//        for (int i = 0; i < SCREEN_WIDTH_IN_TILES; i++) {
//            int[] colorMap = renderHelper.getTileColorMapping(patternTableId, context.backgroundTileIds[i], tileRow);
//            int paletteId = context.backgroundPaletteIds[i];
//            for (int j = 0; j < TILE_WIDTH; j++) {
//                context.backgroundScanline[pixel++] = context.backgroundPalette[paletteId][colorMap[j]];
//            }
//        }
    }
}
