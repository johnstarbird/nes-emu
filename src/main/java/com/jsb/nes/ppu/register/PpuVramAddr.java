package com.jsb.nes.ppu.register;

import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.internal.RegisterLatch;
import com.jsb.nes.ppu.register.internal.VramAddress;
import jakarta.inject.Inject;

import static com.jsb.nes.common.ByteUtil.BYTE_MASK;

/**
 * PPU-VRAM-ADDR register, mapped to $2006 on the CPU bus.  This is a write-only register.  The register
 * is 16 bits wide, but can only be written to 8 bits at a time.  The first write is to the high byte
 * and the second is to the low byte.  Take heed to the usual warning about sharing the latch.
 */
public class PpuVramAddr extends Register8 {
    private static int instanceCount = 0;

    private final RegisterLatch registerLatch;
    private final VramAddress vramAddress;

    @Inject
    public PpuVramAddr(RegisterLatch registerLatch, VramAddress vramAddress) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.registerLatch = registerLatch;
        this.vramAddress = vramAddress;
    }

    public void set(int value) {
        if (registerLatch.isSecondWrite()) {
            vramAddress.setLowByte(value & BYTE_MASK);
        } else {
            vramAddress.setHighByte(value & BYTE_MASK);
        }
    }
}
