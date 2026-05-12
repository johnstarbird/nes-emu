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

        try (InputStream is = this.getClass().getResourceAsStream("/roms/nestest.nes")) {
            if (is == null) {
                System.out.println("Cartridge not found");
                return;
            }
            cartridge.load(new DataInputStream(is));


//            try {
//                while (true) {
//                    cpu.onTick();
//                }
//            } catch (RuntimeException e) {
//                if (!e.getMessage().equals("Test successful")) {
//                    throw e;
//                }
//            }

            for (int trials = 0; trials < 1000; trials++) {
                long startMs = System.currentTimeMillis();
                long startTime = System.nanoTime();

                for (int i = 0; i < 14568; i++) {
                    cpu.onTick();
                }

                long endTime = System.nanoTime();
                long endMs = System.currentTimeMillis();

                long elapsedNanos = endTime - startTime;
                System.out.printf("Ran 14575 cycles in %,d nanoSeconds\n", elapsedNanos);
                System.out.printf("That's like 1,789,773 cycles in %,d nanoseconds\n", elapsedNanos * 1789773 / 14568);
                System.out.printf("Or %,d nanoseconds per cycle\n", elapsedNanos / 14568);
                System.out.printf("%d ms elapsed\n\n\n", endMs - startMs);

                cpu.restartTest();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Hello, world!");
    }
}