package com.jsb.nes.cartridge;

public abstract class Mapper {

    public static final int PRG_16K_PAGESIZE = 0x4000;
    public static final int PRG_32K_PAGESIZE = 0x8000;
    public static final int CHR_4K_PAGESIZE = 0x1000;
    public static final int CHR_8K_PAGESIZE = 0x2000;

    public static final int CHR_RAM_SIZE = 0x8000;  // Not guaranteed to have that much, but it can.

    public static final int CARTRIDGE_START = 0x4020;
    public static final int PRG_RAM_START = 0x6000;     // Usually, but not always
    public static final int PRG_RAM_END = 0x7FFF;
    public static final int PRG_RAM_SIZE = PRG_RAM_END - PRG_RAM_START + 1;
    public static final int PRG_START = 0x8000;
    public static final int PRG_PAGE_2_START = PRG_START + PRG_16K_PAGESIZE;
    public static final int PRG_END = 0xFFFF;

    public abstract byte prgRead(int address);
    public abstract void prgWrite(int address, byte value);

    public abstract int chrRead(int address);
    public abstract void chrWrite(int address, int value);

    public abstract void load(byte[] prgMemory, byte[] chrMemory);
}
