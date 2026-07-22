package com.jsb.nes.cartridge.mapper;

import com.jsb.nes.cartridge.Mapper;

public class Mapper0_NROM extends Mapper {

    boolean isPrgMirrored;
    private byte[] prgMemory;
    private byte[] chrMemory;

    public void load(byte[] prgMemory, byte[] chrMemory) {
        this.prgMemory = prgMemory;
        this.chrMemory = chrMemory;
        isPrgMirrored = (prgMemory.length == PRG_16K_PAGESIZE);
    }

    @Override
    public byte prgRead(int address) {
        // Address within PRG memory
        // PRG_END is highest address, so no need to check upper range
        if (address >= PRG_START) {
            if (isPrgMirrored && address >= PRG_PAGE_2_START) {
                address -= PRG_16K_PAGESIZE;
            }
            return prgMemory[address - PRG_START];
        }

        return 0;
    }

    @Override
    public void prgWrite(int address, byte value) {
        // PRG RAM not supported in Mapper 0.
    }

    @Override
    public int chrRead(int address) {
        return (int) chrMemory[address] & 0xFF;
    }

    @Override
    public void chrWrite(int address, int value) {
        chrMemory[address] = (byte) (value & 0xFF);
    }
}
