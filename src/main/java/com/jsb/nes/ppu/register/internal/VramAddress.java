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
    private static int instanceCount = 0;

    private final AddressIncrementControl addressIncrementControl;
    private final PpuMemory ppuMemory;
    private final ByteUtil byteUtil;

    private int address = 0;

    @Inject
    public VramAddress(AddressIncrementControl addressIncrementControl, PpuMemory ppuMemory, ByteUtil byteUtil) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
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
//        System.out.printf("VRAM read and increment, address is $%04X\n", address);
        int data = ppuMemory.read(address);
        address += addressIncrementControl.getIncrementAmount();
//        System.out.printf("Read value as 0x%02X, address is now $%04X\n", data, address);
        return data;
    }

    public void writeAndIncrement(int data) {
//        System.out.printf("VRAM write and increment, write 0x%02X to address $%04X\n", data, address);
        ppuMemory.write(address, data);
        address += addressIncrementControl.getIncrementAmount();
//        System.out.printf("Address is now $%04X\n", address);
    }
}
