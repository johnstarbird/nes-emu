package com.jsb.nes.ppu.register;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.internal.Loopy;
import com.jsb.nes.ppu.register.internal.RegisterLatch;
import jakarta.inject.Inject;

/**
 * PPU-SCROLL register, mapped to $2005 on the CPU bus.  This is a write-only register, so reads
 * should only come from internal PPU code.  The first write is to the xScroll and the second
 * to the yScroll.  Take heed to the usual warning about sharing the latch.
 */
public class PpuScroll extends Register8 {

    private final RegisterLatch registerLatch;
    private final Loopy loopy;

    private int xScroll;
    private int yScroll;

    @Inject
    public PpuScroll(RegisterLatch registerLatch, Loopy loopy) {
        this.registerLatch = registerLatch;
        this.loopy = loopy;
    }

    public void set(int value) {
        if (registerLatch.isSecondWrite()) {
            yScroll = value & ByteUtil.BYTE_MASK;
            loopy.updateOnScrollWrite2(value);
        } else {
            xScroll = value & ByteUtil.BYTE_MASK;
            loopy.updateOnScrollWrite1(value);
        }
    }

    public int getXScroll() {
        return xScroll;
    }

    public int getYScroll() {
        return yScroll;
    }
}
