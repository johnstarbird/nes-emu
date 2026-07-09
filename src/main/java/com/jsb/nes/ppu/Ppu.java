package com.jsb.nes.ppu;

import com.jsb.nes.common.Clockable;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.VBlankEvent;
import com.jsb.nes.hardware.video.Display;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static com.jsb.nes.ppu.PpuConstants.DRAW_SCANLINE_DOT;
import static com.jsb.nes.ppu.PpuConstants.FULL_SCREEN_WIDTH;
import static com.jsb.nes.ppu.PpuConstants.LAST_DOT;
import static com.jsb.nes.ppu.PpuConstants.PPUSTATUS_FLAGS_RESET_DOT;
import static com.jsb.nes.ppu.PpuConstants.VBLANK_DOT;

@Singleton
public class Ppu implements Clockable {
    private final PpuRegisters registers;
    private final PpuBackgroundRenderer backgroundRenderer;
    private final PpuSpriteRenderer spriteRenderer;
    private final PpuRenderHelper renderHelper;
    private final PpuContext context;
    private final DotScheduler dotScheduler;
    private final Video video;
    private Display display;

    @Inject
    public Ppu(PpuRegisters registers, PpuBackgroundRenderer backgroundRenderer, PpuSpriteRenderer spriteRenderer,
               PpuRenderHelper renderHelper, DotScheduler dotScheduler, Video video) {
        this.registers = registers;
        this.backgroundRenderer = backgroundRenderer;
        this.spriteRenderer = spriteRenderer;
        this.renderHelper = renderHelper;
        this.dotScheduler = dotScheduler;
        this.video = video;

        dotScheduler.schedulePerVisibleScanline(DRAW_SCANLINE_DOT, this::renderScanline);
        dotScheduler.schedulePerScanline(FULL_SCREEN_WIDTH - 1, this::incrementScanline);
        dotScheduler.schedule(VBLANK_DOT, this::startVBlankHandler);
        dotScheduler.schedule(PPUSTATUS_FLAGS_RESET_DOT, this::clearPpuStatusFlags);
        dotScheduler.schedule(LAST_DOT, this::initNewFrame);

        context = new PpuContext();
        initNewFrame();
    }

    @Override
    public void onTick() {
        int currentDot = context.currentDot++;
        dotScheduler.runHandlersForDot(currentDot);
    }

    private void renderScanline() {
        backgroundRenderer.renderScanline(context);
        spriteRenderer.renderScanline(context);
        renderHelper.finalizeScanline(context);
        display.plotScanline(context.currentScanline, context.scanlineOutput);
    }

    private void incrementScanline() {
        context.currentScanline++;
    }

    private void initNewFrame() {
        display = video.getDisplay();
        renderHelper.newFrame(context);
        spriteRenderer.initFrame();
    }

    private void startVBlankHandler() {
        display.done();     // Show the finished frame
        registers.getPpuStatus().setVBlank(true);
        if (registers.getPpuCtrl().isVBlankNmiEnabled()) {
            EventType.VBLANK.notify(new VBlankEvent());
        }
    }

    private void clearPpuStatusFlags() {
        registers.getPpuStatus().setVBlank(false);
        registers.getPpuStatus().setSprite0Hit(false);
        registers.getPpuStatus().setSpriteOverflow(false);
    }

    public void reset() {
        // This method can be implemented for completeness, but there's really nothing that needs
        // to be emulated.
    }
}
