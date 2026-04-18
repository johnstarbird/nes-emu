package com.jsb.nes;

import com.jsb.nes.cartridge.Cartridge;
import jakarta.inject.Inject;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;

public class Nes {
    @Inject
    Cartridge cartridge;

    public void start() {

        byte[] header = { 0x4E, 0x45, 0x53, 0x1A, 0, 0, 10, 20, 0, 0, 0, 0, 0, 0, 0, 0 };
        cartridge.load(new DataInputStream(new ByteArrayInputStream(header)));
        System.out.println("Hello, world!");
    }
}