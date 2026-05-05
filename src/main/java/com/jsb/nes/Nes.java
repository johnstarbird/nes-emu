package com.jsb.nes;

import com.jsb.nes.cartridge.Cartridge;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.cpu.Cpu;
import jakarta.inject.Inject;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Nes {
    @Inject
    Cartridge cartridge;

    @Inject
    Cpu cpu;

    public void start() {

//        byte[] header = { 0x4E, 0x45, 0x53, 0x1A, 0, 0, 10, 20, 0, 0, 0, 0, 0, 0, 0, 0 };
//        cartridge.load(new DataInputStream(new ByteArrayInputStream(header)));

        try (InputStream is = this.getClass().getResourceAsStream("/com/jsb/nes/roms/nestest.nes")) {
            if (is == null) {
                System.out.println("Cartridge not found");
                return;
            }
            cartridge.load(new DataInputStream(is));

            for (int i = 0; i < 50; i++) {
                cpu.onTick();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Hello, world!");
    }
}