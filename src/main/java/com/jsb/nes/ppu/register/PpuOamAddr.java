package com.jsb.nes.ppu.register;

import com.jsb.nes.common.Register8;
import com.jsb.nes.ppu.register.internal.OamAddress;
import jakarta.inject.Inject;

/**
 * PPU-OAM-ADDR register, mapped to $2003 on the CPU bus.  This is a write-only register, so reads
 * should only come from internal PPU code.
 */
public class PpuOamAddr extends Register8 {

    private final OamAddress oamAddress;

    @Inject
    public PpuOamAddr(OamAddress oamAddress) {
        this.oamAddress = oamAddress;
    }

    public int get() {
        return oamAddress.get();
    }

    public void set(int address) {
        oamAddress.set(address);
    }
}
