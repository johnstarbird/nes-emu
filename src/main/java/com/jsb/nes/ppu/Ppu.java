package com.jsb.nes.ppu;

import com.jsb.nes.common.Clockable;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.VBlankEvent;
import com.jsb.nes.hardware.video.Display;
import com.jsb.nes.hardware.video.Video;
import jakarta.inject.Inject;

import static com.jsb.nes.ppu.PpuConstants.FRAME_END_DOT;
import static com.jsb.nes.ppu.PpuConstants.FULL_SCREEN_WIDTH;
import static com.jsb.nes.ppu.PpuConstants.LAST_VISIBLE_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.VBLANK_FR_DOT;

public class Ppu implements Clockable {

    private final PpuRegisters registers;
    private final PpuBackgroundRenderer backgroundRenderer;
    private final PpuRenderHelper renderHelper;
    private final PpuContext context;
    private final Video video;
    private Display display;

    @Inject
    public Ppu(PpuRegisters registers, PpuBackgroundRenderer backgroundRenderer, PpuRenderHelper renderHelper,
               Video video) {
        this.registers = registers;
        this.backgroundRenderer = backgroundRenderer;
        this.renderHelper = renderHelper;
        this.video = video;

        context = new PpuContext();
        initNewFrame();
    }

    @Override
    public void onTick() {
        if (context.currentScanlineDot == 1 && context.currentScanline <= LAST_VISIBLE_SCANLINE) {
            renderScanline();
        }
        if (context.currentFrameDot == VBLANK_FR_DOT) {
            display.done();     // Show the finished frame
            registers.getPpuStatus().setVBlank(true);
            EventType.VBLANK.notify(new VBlankEvent());
        }

        if (++context.currentScanlineDot == FULL_SCREEN_WIDTH) {
            context.currentScanlineDot = 0;
            context.currentScanline++;
        }
        if (++context.currentFrameDot == FRAME_END_DOT) {
            initNewFrame();
        }
    }

    private void renderScanline() {
        backgroundRenderer.renderScanline(context);
        renderHelper.finalizeScanline(context);
        display.plotScanline(context.currentScanline, context.scanlineOutput);
    }

    private void initNewFrame() {
        display = video.getDisplay();
        renderHelper.newFrame(context);
    }
}
