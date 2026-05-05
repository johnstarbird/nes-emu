package com.jsb.nes.cartridge;

public abstract class Mapper {

    public static final int PRG_PAGESIZE = 0x4000;  // 16 KiB
    public static final int CHR_PAGESIZE = 0x2000;  // 8 KiB

    public static final int CARTRIDGE_START = 0x4020;
    public static final int PRG_START = 0x8000;
    public static final int PRG_PAGE_2_START = PRG_START + PRG_PAGESIZE;
    public static final int PRG_END = 0xFFFF;

    public abstract byte prgRead(int address);
    public abstract void prgWrite(int address, byte value);

    public abstract byte chrRead(int address);
    public abstract void chrWrite(int address, byte value);

    public abstract void load(byte[] prgMemory, byte[] chrMemory);
}
