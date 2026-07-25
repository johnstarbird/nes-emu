package com.jsb.nes.ppu.register;

import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.internal.Loopy;
import com.jsb.nes.ppu.register.internal.RegisterLatch;
import com.jsb.nes.ppu.register.internal.VramAddress;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import static com.jsb.nes.common.ByteUtil.BYTE_MASK;

/**
 * PPU-VRAM-ADDR register, mapped to $2006 on the CPU bus.  This is a write-only register.  The register
 * is 16 bits wide, but can only be written to 8 bits at a time.  The first write is to the high byte
 * and the second is to the low byte.  Take heed to the usual warning about sharing the latch.
 */
@Singleton
public class PpuVramAddr extends Register8 {
    private final RegisterLatch registerLatch;
    private final VramAddress vramAddress;
    private final Loopy loopyRegister;

    @Inject
    public PpuVramAddr(RegisterLatch registerLatch, VramAddress vramAddress, Loopy loopyRegister) {
        this.registerLatch = registerLatch;
        this.vramAddress = vramAddress;
        this.loopyRegister = loopyRegister;
    }

    public void set(int value) {
        value &= BYTE_MASK;
        if (registerLatch.isSecondWrite()) {
            vramAddress.setLowByte(value);
            loopyRegister.updateOnPpuAddrWrite2(value);
        } else {
            vramAddress.setHighByte(value);
            loopyRegister.updateOnPpuAddrWrite1(value);
        }
    }
}
