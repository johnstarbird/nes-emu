package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.common.BitFields;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.ScrollUpdateEvent;
import com.jsb.nes.ppu.DotScheduler;
import com.jsb.nes.ppu.register.PpuCtrl;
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

    // Bitfields for accessing various pieces of register
    private final BitFields<PpuCtrl.PpuCtrlFields> ppuCtrlFields = new BitFields<>(PpuCtrl.PpuCtrlFields.class);
    private final BitFields<ScrollRegister> scrollFields = new BitFields<>(ScrollRegister.class);
    private final BitFields<VramRegister1> vramRegister1Fields = new BitFields<>(VramRegister1.class);
    private final BitFields<VramRegister2> vramRegister2Fields = new BitFields<>(VramRegister2.class);
    private final BitFields<CoarseYSplit> coarseYSplitFields = new BitFields<>(CoarseYSplit.class);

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
     * PPU_CTRL has just been written.  Update the nametable in t.
     * @param value The value written into the PPU_CTRL register
     */
    public void updateOnPpuCtrlWrite(int value) {
        tNametable = ppuCtrlFields.fromField(PpuCtrl.PpuCtrlFields.BASE_NAMETABLE_ID, value);
    }

    /**
     * PPU_SCROLL has just been written with write latch false.  Update the X scroll.
     * @param value The value written into the PPU_SCROLL register
     */
    public void updateOnScrollWrite1(int value) {
        tCoarseX = scrollFields.fromField(ScrollRegister.COARSE, value);
        fineX = scrollFields.fromField(ScrollRegister.FINE, value);
    }

    /**
     * PPU_SCROLL has just been written with write latch true.  Update the Y scroll.
     * @param value The value written into the PPU_SCROLL register
     */
    public void updateOnScrollWrite2(int value) {
        tCoarseY = scrollFields.fromField(ScrollRegister.COARSE, value);
        tFineY = scrollFields.fromField(ScrollRegister.FINE, value);
    }

    /**
     * PPU_ADDR has just been written with write latch false.  Update the affected fields in t.
     * Note that fine Y is three bits, but the VRAM addr register only gives us two.  That's just
     * how it works; the high bit is lost.
     * @param value The value written into the PPU_ADDR register
     */
    public void updateOnPpuAddrWrite1(int value) {
        tFineY = vramRegister1Fields.fromField(VramRegister1.FINE_Y, value);
        tNametable = vramRegister1Fields.fromField(VramRegister1.NAMETABLE, value);

        int newHighCoarseY = vramRegister1Fields.fromField(VramRegister1.HIGH_COARSE_Y, value);
        tCoarseY = coarseYSplitFields.setField(CoarseYSplit.HIGH, tCoarseY, newHighCoarseY);
    }

    /**
     * PPU_ADDR has just been written with write latch false.  Update the affected fields in t.
     * Then update v with values from t.
     * @param value The value written into the PPU_ADDR register
     */
    public void updateOnPpuAddrWrite2(int value) {
        tCoarseX = vramRegister2Fields.fromField(VramRegister2.COARSE_X, value);
        int newLowCoarseY = vramRegister2Fields.fromField(VramRegister2.LOW_COARSE_Y, value);
        tCoarseY = coarseYSplitFields.setField(CoarseYSplit.LOW, tCoarseY, newLowCoarseY);

        copyT2V();
    }


    /**
     * The PPUADDR second-byte has been written, so copy T to V.
     */
    public void copyT2V() {
        if ((vCoarseX != tCoarseX) || (vCoarseY != tCoarseY) || (vFineY != tFineY) || (vNametable != tNametable)) {
            vCoarseX = tCoarseX;
            vCoarseY = tCoarseY;
            vFineY = tFineY;
            vNametable = tNametable;
            ScrollUpdateEvent event = new ScrollUpdateEvent();
            EventType.SCROLL_UPDATE.notify(event);
        }
    }

    private enum ScrollRegister {
        @BitFields.BitField(offset=0, size = 3) FINE,
        @BitFields.BitField(offset=3, size = 5) COARSE,
    }

    // One of the weird artifacts of the VRAM writes is that the two writes split the coarse Y value.
    // We have to update the register in pieces.

    private enum VramRegister1 {
        @BitFields.BitField(offset=0, size=2) HIGH_COARSE_Y,
        @BitFields.BitField(offset=2, size=2) NAMETABLE,
        @BitFields.BitField(offset=4, size=2) FINE_Y,
    }
    private enum VramRegister2 {
        @BitFields.BitField(offset=0, size=5) COARSE_X,
        @BitFields.BitField(offset=5, size=3) LOW_COARSE_Y,
    }

    private enum CoarseYSplit {
        @BitFields.BitField(offset=0, size=3) LOW,
        @BitFields.BitField(offset=3, size=2) HIGH,
    }
}
