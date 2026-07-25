package com.jsb.nes.ppu;

import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.ppu.register.PpuMask;
import com.jsb.nes.ppu.register.internal.Loopy;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.Arrays;

import static com.jsb.nes.ppu.PpuConstants.SCREEN_WIDTH_IN_TILES;
import static com.jsb.nes.ppu.PpuConstants.TILE_WIDTH;
import static com.jsb.nes.ppu.PpuConstants.VISIBLE_SCREEN_WIDTH;

@Singleton
public class PpuBackgroundRenderer {
    private final PpuRegisters ppuRegisters;
    private final PpuBackgroundRenderHelper backgroundRenderHelper;
    private final PpuRenderHelper renderHelper;
    private final Loopy loopyRegister;
    private boolean isScrollChanged;    // Loopy has updated mid-row, and cached tiles may be out-of-date

    @Inject
    public PpuBackgroundRenderer(PpuRegisters ppuRegisters, PpuBackgroundRenderHelper backgroundRenderHelper,
                                 PpuRenderHelper renderHelper, Loopy loopyRegister) {
        this.ppuRegisters = ppuRegisters;
        this.backgroundRenderHelper = backgroundRenderHelper;
        this.renderHelper = renderHelper;
        this.loopyRegister = loopyRegister;
        EventType.SCROLL_UPDATE.listen(Entity.PPU, event -> isScrollChanged = true);
    }

    /**
     * Initialize a new scanline.  This is done at the start of the frame, or whenever something meaningful
     * changes during HBlank.
     * @param context Context to initialize
     */
    private void initNextScanline(PpuContext context) {
        backgroundRenderHelper.loadTileInfoForRow(context);
        isScrollChanged = false;
    }

    public void renderScanline(PpuContext context) {
        final PpuMask ppuMask = ppuRegisters.getPpuMask();
        if (!ppuMask.isBackgroundRenderingEnabled()) {
            Arrays.fill(context.backgroundScanline, context.backgroundPalette[0][0]);
            return;
        }

        if (context.currentScanline == 0 || loopyRegister.getFineY() == 0 || isScrollChanged) {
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

        if (!ppuMask.isBackgroundLeft8Shown()) {
            Arrays.fill(context.backgroundScanline, 0, 8, context.backgroundPalette[0][0]);
        }
    }
}
