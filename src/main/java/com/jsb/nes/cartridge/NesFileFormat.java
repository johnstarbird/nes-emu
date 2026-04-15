package com.jsb.nes.cartridge;

/**
 * NES File format.  Right now it's for NES 1.0, which works with the vast majority of
 * cartridges.  If anything requires NES 2.0, I can always implement it.
 */
public class NesFileFormat {
    /*
     * Cartridge data is variable size, depending on how many pages of ROM there are.  The
     * following are the sections of the ROM data, with lengths and page sizes.
     */
    public static final int HEADER_SIZE = 16;
    public static final int TRAINER_SIZE = 512;
    public static final int PRG_ROM_PAGE_SIZE = 16384;
    public static final int CHR_ROM_PAGE_SIZE = 8192;
    public static final int PLAYCHOICE_INST_ROM_SIZE = 8192;    // Very rare, not implemented
    public static final int PLAYCHOICE_PROM_SIZE = 32;          // Very rare, not implemented
    public static final int TITLE_TRAILER = 128;                // Not used

}
