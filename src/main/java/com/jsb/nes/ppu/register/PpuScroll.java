package com.jsb.nes.ppu.register;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.common.OamAddress;
import com.jsb.nes.ppu.register.common.RegisterLatch;
import jakarta.inject.Inject;

/**
 * PPU-SCROLL register, mapped to $2005 on the CPU bus.  This is a write-only register, so reads
 * should only come from internal PPU code.  The first write is to the xScroll and the second
 * to the yScroll.  Take heed to the usual warning about sharing the latch.
 */
public class PpuScroll {

    private final RegisterLatch registerLatch;

    private int xScroll;
    private int yScroll;

    @Inject
    public PpuScroll(RegisterLatch registerLatch) {
        this.registerLatch = registerLatch;
    }

    public void set(int value) {
        if (registerLatch.isSecondWrite()) {
            yScroll = value & ByteUtil.BYTE_MASK;
        } else {
            xScroll = value & ByteUtil.BYTE_MASK;
        }
    }

    public int getXScroll() {
        return xScroll;
    }

    public int getYScroll() {
        return yScroll;
    }
}
