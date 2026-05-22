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

    final int[] baseAddr;

    NameTableMirror(int[] baseAddr) {
        this.baseAddr = baseAddr;
    }

    public int translate(int address, int bank) {
        return baseAddr[bank] | (address & VRAM_ADDRESS_MASK);
    }
}
