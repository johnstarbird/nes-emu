package com.jsb.nes.ppu.register;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.internal.VramAddress;
import jakarta.inject.Inject;

/**
 * PPU-VRAM-DATA register, mapped to $2006 on the CPU bus.  This is a read-write register, with one
 * caveat on read.  The internal PPU bus is too slow to return the actual VRAM value to the CPU in
 * the same cycle that it was read, so it reads it into an internal buffer and returns the previously
 * read value.  In other words, if you want the actual value you're reading, read this register
 * twice in a row.
 * <b>
 * Of course, if you're reading multiple bytes of contiguous data, you only need to read the first byte
 * once to prime the buffer.  Since the address auto-increments, you can read once for each byte
 * retrieved; there's just a one-cycle delay for each value.  Then at the end, you have to read once
 * more to get the final value from the buffer.
 */
public class PpuVramData extends Register8 {

    private final VramAddress vramAddress;

    private int previousRead = 0;

    @Inject
    public PpuVramData(VramAddress vramAddress) {
        this.vramAddress = vramAddress;
    }

    public int get() {
        int data = previousRead;
        previousRead = vramAddress.readAndIncrement();
        return data;
    }

    public void set(int data) {
//        System.out.printf("Writing 0x%02X to PPUVRAMDATA\n", data);
        vramAddress.writeAndIncrement(data & ByteUtil.BYTE_MASK);
    }
}
