package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.ppu.PpuMemory;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * This is a common class that manages the 16-bit PPU VRAM address.
 */
@Singleton
public class VramAddress {
    private final AddressIncrementControl addressIncrementControl;
    private final PpuMemory ppuMemory;
    private final ByteUtil byteUtil;

    private int address = 0;

    @Inject
    public VramAddress(AddressIncrementControl addressIncrementControl, PpuMemory ppuMemory, ByteUtil byteUtil) {
        this.addressIncrementControl = addressIncrementControl;
        this.ppuMemory = ppuMemory;
        this.byteUtil = byteUtil;
    }

    public void setLowByte(int value) {
        address = byteUtil.replaceLowByte(address, value);
    }

    public void setHighByte(int value) {
        address = byteUtil.replaceHighByte(address, value);
    }

    public int readAndIncrement() {
        int data = ppuMemory.read(address);
        address += addressIncrementControl.getIncrementAmount();
        return data;
    }

    public void writeAndIncrement(int data) {
        ppuMemory.write(address, data);
        address += addressIncrementControl.getIncrementAmount();
    }
}
