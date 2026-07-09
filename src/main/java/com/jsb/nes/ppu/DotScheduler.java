package com.jsb.nes.ppu;

import jakarta.inject.Singleton;

import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import static com.jsb.nes.ppu.PpuConstants.FIRST_VISIBLE_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.LAST_VISIBLE_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.PRE_RENDER_SCANLINE;
import static com.jsb.nes.ppu.PpuConstants.frameDot;

/**
 * Single point for handling all actions that happen at a particular dot
 * on a particular scanline.  This saves us from having to check for multiple
 * possible actions at each dot.
 * <br>
 * Basically, we have a list of handlers ordered by which dot number within
 * the frame it needs to fire on.  That way, we only need to check a single
 * value to see if the next event needs to fire.
 * <br>
 * If a handler needs to fire on every visible scanline, it is replicated
 * for each scanline.
 */
// TODO:  MMC3 will require the cartridge to register.  Must have a corresponding
// TODO:  deregistration function for cartridge removal as well.
@Singleton
public class DotScheduler {

    private final List<DotHandler> handlers = new LinkedList<>();
    private Iterator<DotHandler> iterator;
    private DotHandler nextHandler;
    private int nextScheduledDot;

    /**
     * Schedule a handler to fire on the given dot of the given scanline
     * @param scanline Scanline event occurs on
     * @param dotNum Dot number within the scanline
     * @param handler Handler to run when the specified dot is encountered.
     */
    public void schedule(int scanline, int dotNum, Runnable handler) {
        schedule(frameDot(scanline, dotNum), handler);
    }

    /**
     * Schedule a handler to fire on the given dot
     * @param dotNum Absolute dot number within the frame
     * @param handler Handler to run when the specified dot is encountered.
     */
    public void schedule(int dotNum, Runnable handler) {
        scheduleHandler(dotNum, handler);
        finishScheduling();
    }

    /**
     * Schedule a handler for the given dot on each visible scanline.
     * @param dotNum Dot number within each scanline
     * @param handler Handler to run when the specified dot is encountered.
     */
    public void schedulePerVisibleScanline(int dotNum, Runnable handler) {
        for (int i = FIRST_VISIBLE_SCANLINE; i <= LAST_VISIBLE_SCANLINE; i++) {
            scheduleHandler(frameDot(i, dotNum), handler);
        }
        finishScheduling();
    }

    /**
     * Schedule a handler for the given dot on every scanline.
     * @param dotNum Dot number within each scanline
     * @param handler Handler to run when the specified dot is encountered.
     */
    public void schedulePerScanline(int dotNum, Runnable handler) {
        for (int i = FIRST_VISIBLE_SCANLINE; i <= PRE_RENDER_SCANLINE; i++) {
            scheduleHandler(frameDot(i, dotNum), handler);
        }
        finishScheduling();
    }

    /**
     * Run any handlers that are scheduled to run on this dot.  If any handlers were
     * skipped because the dot number increased by more than one, run those as well.
     * @param dotNum The current dot number.
     */
    public void runHandlersForDot(int dotNum) {
        while (dotNum >= nextScheduledDot) {
            nextHandler.handler().run();
            if (iterator.hasNext()) {
                nextHandler = iterator.next();
                nextScheduledDot = nextHandler.dotNum();
            } else {
                reset();
                break;
            }
        }
    }

    // Schedule a handler by adding it to the list
    private void scheduleHandler(int dotNum, Runnable handler) {
        handlers.add(new DotHandler(dotNum, handler));
    }

    // Sort the handlers and prepare the run for the next frame.  All handlers should
    // be added before anything runs, so efficiency is not important here.
    private void finishScheduling() {
        handlers.sort(Comparator.comparingInt(DotHandler::dotNum));
        reset();
    }

    // Reset all pointers to the beginning of the list.
    private void reset() {
        iterator = handlers.iterator();
        nextHandler = iterator.next();
        nextScheduledDot = nextHandler.dotNum();
    }

    // Record used to store handlers
    private record DotHandler(int dotNum, Runnable handler) {
    }
}
