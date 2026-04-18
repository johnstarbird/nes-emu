package com.jsb.nes.cartridge;

public record CartridgeContent (
        HeaderData headerData,
        byte[] trainerData,
        byte[] prgRomData,
        byte[] chrRomData) {

    public record HeaderData(
            int prgRomSize,     // In bytes
            int chrRomSize,     // In bytes.
            byte flags6,
            byte flags7) {
    }
}
