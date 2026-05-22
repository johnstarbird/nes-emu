package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.common.ByteUtil;
import jakarta.inject.Inject;

/**
 * This is a common class that manages the 16-bit PPU VRAM address.
 */
public class VramAddress {

    private final AddressIncrementControl addressIncrementControl;
    private final ByteUtil byteUtil;

    private int address = 0;

    @Inject
    public VramAddress(AddressIncrementControl addressIncrementControl, ByteUtil byteUtil) {
        this.addressIncrementControl = addressIncrementControl;
        this.byteUtil = byteUtil;
    }

    public void setLowByte(int value) {
        address = byteUtil.replaceLowByte(address, value);
    }

    public void setHighByte(int value) {
        address = byteUtil.replaceHighByte(address, value);
    }

    public int readAndIncrement() {
        // TODO:  Read VRAM memory
        int data = 0;
        address += addressIncrementControl.getIncrementAmount();
        return data;
    }

    public void writeAndIncrement(int data) {
        // TODO:  Write VRAM memory
        address += addressIncrementControl.getIncrementAmount();
    }
}
