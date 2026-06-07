package com.jsb.nes.ppu;

/**
 * Enum to map name table addresses to the vram array
 */
public enum NameTableMirror {
    HORIZONTAL(new int[] {0x0000, 0x0000, 0x0400, 0x0400}),
    VERTICAL(new int[] {0x0000, 0x0400, 0x0000, 0x0400}),
    SINGLE_LOWER_BANK(new int[] {0x0000, 0x0000, 0x0000, 0x0000}),
    SINGLE_UPPER_BANK(new int[] {0x0400, 0x0400, 0x0400, 0x0400}),
    FOUR_WAY(new int[] {0x0000, 0x0400, 0x0800, 0x0C00})
    ;

    public static final int VRAM_ADDRESS_MASK = 0x03FF;
    private static final int BANK_MASK = 0x0C00;     // Bits 10-11
    private static final int BANK_SHIFT = 10;

    final int[] baseAddr;

    NameTableMirror(int[] baseAddr) {
        this.baseAddr = baseAddr;
    }

    public int translate(int address) {
        return getBaseAddr(address) | (address & VRAM_ADDRESS_MASK);
    }

    private int getBaseAddr(int address) {
        int bank = (address & BANK_MASK) >> BANK_SHIFT;
        return baseAddr[bank];
    }
}
