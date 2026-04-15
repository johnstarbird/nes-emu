package com.jsb.nes.cartridge;

public record CartridgeContent (
        HeaderData headerData,
        byte[] trainerData,
        byte[] prgRomData,
        byte[] chrRomData) {

    public record HeaderData(
            int prgRomSize,     // In 16 KiB pages
            int chrRomSize,     // In 8 KiB pages.  If 0, uses CHR-RAM instead
            byte flags6,
            byte flags7) {
    }
}
