package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.ppu.Oam;
import jakarta.inject.Inject;

/**
 * This is a common class that manages the 8-bit OAM address.
 */
public class OamAddress {

    private final Oam oam;

    private int address = 0;

    @Inject
    public OamAddress(Oam oam) {
        this.oam = oam;
    }

    public void set(int address) {
        this.address = address & ByteUtil.BYTE_MASK;
    }

    public int get() {
        return address;
    }

    public int read() {
        return oam.read(address);
    }

    public void writeAndIncrement(int data) {
        oam.write(address, data);
        address = (address + 1) & ByteUtil.BYTE_MASK;
    }
}
