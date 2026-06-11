package com.jsb.nes.ppu.register.internal;

/**
 * This class provides the latching capability for PPU-SCROLL and PPU-ADDR.  Each register uses sixteen bits
 * internally, but only writes eight at a time.  The latch is a one-bit toggle that indicates whether the
 * first or second eight bits are being written, and it toggles automatically when written.
 * <p>
 * Now the bad news.  There's only one latch bit, and the scroll and address registers share it.  This means
 * that if a single write is done to the two registers sequentially, the first write will be to the low
 * eight bits of the first register, and the second to the high eight bits of the second register.  So
 * don't do that.
 * <p>
 * In addition to the effects on the scroll and address registers, the latch bit will be cleared when
 * the PPU-STATUS register is read.  So again, don't read the status register in between your two
 * writes to one of the other registers.
 */
public class RegisterLatch {
    private static int instanceCount = 0;

    private boolean secondWriteLatch = false;

    public void RegisterLatch() {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
    }

    /**
     * Indicates whether a register is on its second write or first.  As a side effect, the value is
     * toggled.
     * @return Whether the register is on its second write.
     */
    public boolean isSecondWrite() {
        boolean value = secondWriteLatch;
        secondWriteLatch = !secondWriteLatch;
        return value;
    }

    /**
     * Clear the latch, no matter what its state is.
     */
    public void clearLatch() {
        secondWriteLatch = false;
    }
}
