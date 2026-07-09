package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.ppu.DotScheduler;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static com.jsb.nes.ppu.PpuConstants.COPY_HOR_T_TO_V_DOT;
import static com.jsb.nes.ppu.PpuConstants.COPY_VERT_T_TO_V_DOT;
import static com.jsb.nes.ppu.PpuConstants.INCREMENT_Y_DOT;
import static com.jsb.nes.ppu.PpuConstants.PRE_RENDER_SCANLINE;

/**
 * This class represents the internal registers, first described by a user whose
 * screen name was "Loopy".  There are four internal registers, named here as
 * they are in external documents:
 * <ul>
 *   <li>v:  Pointer to current VRAM address being drawn.  Broken down, from least
 *   significant bit, as: </li>
 *   <ul>
 *     <li>5 bits coarse X scroll</li>
 *     <li>5 bits coarse Y scroll</li>
 *     <li>2 bits nametable</li>
 *     <li>3 bits fine Y scroll</li>
 *   </ul>
 *   <li>t:  Temporary pointer, used to load v</li>
 *   <li>x:  Fine X scroll, 3 bits</li>
 *   <li>w:  Latch bit; implemented here in {@link RegisterLatch}</li>
 * </ul>
 * @see <a href="https://www.nesdev.org/wiki/PPU_scrolling">NES Wiki: PPU Scrolling</a>
 */

@Singleton
public class Loopy {

    private static final int COARSE_SCROLL_BITS = 5;
    private static final int FINE_SCROLL_BITS = 3;
    private static final int NAMETABLE_BITS = 2;

    private static final int COARSE_SCROLL_MAX = (1 << COARSE_SCROLL_BITS) - 1;
    private static final int COARSE_SCROLL_MASK = (1 << COARSE_SCROLL_BITS) - 1;
    private static final int COARSE_Y_OVERFLOW = 30;    // 240 lines / 8.  Max valid value is 29.
    private static final int FINE_SCROLL_MAX = (1 << FINE_SCROLL_BITS) - 1;
    private static final int FINE_SCROLL_MASK = (1 << FINE_SCROLL_BITS) - 1;

    private static final int HORIZONTAL_NAMETABLE_BIT = 0x01;
    private static final int VERTICAL_NAMETABLE_BIT = 0x02;

    private int vCoarseX, vCoarseY;
    private int vFineY;
    private int vNametable;
    private int tCoarseX, tCoarseY;
    private int tFineY;
    private int tNametable;
    private int fineX;

    @Inject
    public Loopy(DotScheduler dotScheduler) {
        // These events happen on all visible scanlines, plus pre-render
        dotScheduler.schedulePerVisibleScanline(INCREMENT_Y_DOT, this::incrementYScroll);
        dotScheduler.schedule(PRE_RENDER_SCANLINE, INCREMENT_Y_DOT, this::incrementYScroll);
        dotScheduler.schedulePerVisibleScanline(COPY_HOR_T_TO_V_DOT, this::resetXScroll);
        dotScheduler.schedule(PRE_RENDER_SCANLINE, COPY_HOR_T_TO_V_DOT, this::resetXScroll);
        dotScheduler.schedule(COPY_VERT_T_TO_V_DOT, this::resetYScroll);
    }


    /**
     * Method to get the v register.  Since we don't store it as a single value, we have to
     * build it on the fly.
     * @return Value of the internal v register
     */
    public int getV() {
        int v = vFineY;
        v = (v << NAMETABLE_BITS) | vNametable;
        v = (v << COARSE_SCROLL_BITS) | vCoarseY;
        v = (v << COARSE_SCROLL_BITS) | vCoarseX;
        return v;
    }

    /**
     * Method to get the v register as an address offset from beginning of nametable address
     * space.  For this purpose, we aren't interested in the fine Y scroll.
     * @return Value of the internal v register
     */
    public int getVAsAddressOffset() {
        int v = vNametable;
        v = (v << COARSE_SCROLL_BITS) | vCoarseY;
        v = (v << COARSE_SCROLL_BITS) | vCoarseX;
        return v;
    }

    public void updateXScroll(int newValue) {
        tCoarseX = newValue >> FINE_SCROLL_BITS;
        fineX = newValue & FINE_SCROLL_MASK;
    }

    public void updateYScroll(int newValue) {
        tCoarseY = newValue >> FINE_SCROLL_BITS;
        tFineY = newValue & FINE_SCROLL_MASK;
    }

    public void updateNametable(int newValue) {
        tNametable = newValue;
    }

    public int getCoarseX() {
        return vCoarseX;
    }

    public int getCoarseY() {
        return vCoarseY;
    }

    public int getFineX() {
        return fineX;
    }

    public int getFineY() {
        return vFineY;
    }

    public int getNametable() {
        return vNametable;
    }

    /**
     * Increment the coarse X scroll value.  Used when stepping across the screen to
     * draw a scanline.
     */
    public void incrementXScroll() {
        // This is a fancy way of saying increment coarse X, and overflow into the
        // horizontal nametable bit (as a 0-1 toggle).
        vCoarseX++;
        vNametable ^= vCoarseX >> COARSE_SCROLL_BITS;
        vCoarseX &= COARSE_SCROLL_MASK;
    }

    /**
     * Increment the Y scroll to the next scanline.
     */
    public void incrementYScroll() {
        if (vFineY < FINE_SCROLL_MAX) {
            vFineY++;
            return;
        }

        // Wrap fine Y, overflow to coarse Y
        vFineY = 0;

        // Note that COARSE_Y_OVERFLOW is 30.  The normal case is when coarse Y wraps from
        // 29 to 30.  Then it resets to 0 and toggles the nametable vertical bit.  Also
        // note that coarse Y can be explicitly set to 30 or 31 with strange results, but
        // some games use it.  When it wraps after 31, it does not affect the nametable.
        vCoarseY = (vCoarseY + 1) & COARSE_SCROLL_MASK;
        if (vCoarseY == COARSE_Y_OVERFLOW) {
            vCoarseY = 0;
            vNametable ^= VERTICAL_NAMETABLE_BIT;
        }
    }

    /**
     * The scanline has been rendered, and we need to reset the v register value for the
     * next scanline.  Copy it in from the t register.  Note that fine X is in its own
     * register, so does not get copied.
     */
    public void resetXScroll() {
        vCoarseX = tCoarseX;
        // Copy just the horizontal bit
        vNametable = (vNametable & VERTICAL_NAMETABLE_BIT) | (tNametable & HORIZONTAL_NAMETABLE_BIT);
    }

    /**
     * We've hit the copy-vertical-t-to-v dot on the pre-render scanline.  Technically,
     * it'll do this constantly from dot 280 to 304.  I'm hoping I can get away with
     * just doing it at 304.  If not, I'll have to refine it.
     */
    public void resetYScroll() {
        vCoarseY = tCoarseY;
        vFineY = tFineY;
        // Copy just the vertical bit
        vNametable = (tNametable & VERTICAL_NAMETABLE_BIT) | (vNametable & HORIZONTAL_NAMETABLE_BIT);
    }

    /**
     * The PPUADDR second-byte has been written, so copy T to V.
     */
    public void updateOnPpuaddrWrite2() {
        vCoarseX = tCoarseX;
        vCoarseY = tCoarseY;
        vFineY = tFineY;
        vNametable = tNametable;
    }
}
