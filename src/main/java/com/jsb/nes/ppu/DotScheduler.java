package com.jsb.nes.ppu;

import jakarta.inject.Singleton;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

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
// TODO:  MMC3 will require the cartridge to add handlers.  We also need to be
// TODO:  able to remove those handlers for cartridge removal.
@Singleton
public class DotScheduler {

    private final List<DotHandler> handlers = new LinkedList<>();
    private ListIterator<DotHandler> iterator;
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

    public void scheduleOneShot(int scanline, int dotNum, Runnable handler) {
        scheduleOneShot(frameDot(scanline, dotNum), handler);
    }

    /**
     * Dynamically schedule a one-shot handler.  <b>Warning:</b>  If the one-shot
     * handler is scheduled to run before the next dot, it will always be run next,
     * even if the schedule point is earlier than the current dot.
     * @param dotNum The dot number at which the handler should be run
     * @param handler Handler to run when the specified dot is encountered.
     */
    public void scheduleOneShot(int dotNum, Runnable handler) {
        // This whole rigamarole is a bit complicated, but it's not too bad once
        // you look at it.  For reference, let the following diagram represent
        // the list, with the letters being the dot handlers and the carets
        // being pointers that the ListIterator might use:
        //
        //     A   B   C   D   E   F
        //   ^   ^   ^   ^   ^   ^   ^
        // As an example, we might say that the C handler is next to be called.
        // In this case, the nextHandler variable points to C, and the iterator
        // points between C and D.  We want to insert the new dot handler in
        // the correct place.  If that happens to be before C, we'll also have
        // to make sure that the nextHandler variable winds up pointing to it:
        //           end-↓   ↓-start
        //     A   B   n   C   D   E   F
        //   ^   ^   ^   ^   ^   ^   ^   ^
        // Here nextHandler now indicates the new handler, and the iterator points
        // between the new handler and C.
        //
        // For another example, let's say that the new handler goes before E:
        //               ↓
        //     A   B   C   D   n   E   F
        //   ^   ^   ^   ^   ^   ^   ^   ^
        // The nextHandler should still contain C, and the iterator should finish
        // pointing to the same place it started.
        DotHandler dotHandler = new DotHandler(dotNum, handler, true);

        // Figure out where this new dot handler goes.  The count starts at one
        // to make things line up correctly.
        int count = 1;
        while (dotNum > nextHandler.dotNum() && iterator.hasNext()) {
            nextHandler = iterator.next();
            count++;
        }

        // We either found the handler that goes after the new one, or we hit the
        // end of the list.  Either way, insert the new handler into the list
        if (dotNum > nextHandler.dotNum()) {
            // The new handler fires later than all others, so it goes at the end
            iterator.add(dotHandler);
            iterator.previous();
        } else {
            // We just passed the correct spot, so back up and insert
            iterator.previous();
            iterator.add(dotHandler);
        }

        // Then, back up the pointer to the correct place.  This whole procedure
        // seems a bit wonky, but it's faster than creating a new iterator.  And in
        // reality, the most likely scenario is that the new handler will be the
        // next one to fire.
        while (count-- > 0) {
            iterator.previous();
        }

        // Finally, restore the next handler pointer to the correct dot handler
        nextHandler = iterator.next();
    }

    /**
     * Run any handlers that are scheduled to run on this dot.  If any handlers were
     * skipped because the dot number increased by more than one, run those as well.
     * @param dotNum The current dot number.
     */
    public void runHandlersForDot(int dotNum) {
        while (dotNum >= nextScheduledDot) {
            nextHandler.handler().run();
            if (nextHandler.oneShot) {
                iterator.remove();
            }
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
        handlers.add(new DotHandler(dotNum, handler, false));
    }

    // Sort the handlers and prepare the run for the next frame.  All handlers should
    // be added before anything runs, so efficiency is not important here.
    private void finishScheduling() {
        handlers.sort(Comparator.comparingInt(DotHandler::dotNum));
        reset();
    }

    private void reset() {
        iterator = handlers.listIterator();
        nextHandler = iterator.next();
        nextScheduledDot = nextHandler.dotNum();
    }

    // Record used to store handlers
    private record DotHandler(int dotNum, Runnable handler, boolean oneShot) {
    }
}
