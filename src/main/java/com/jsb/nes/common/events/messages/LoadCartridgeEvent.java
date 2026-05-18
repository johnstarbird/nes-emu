package com.jsb.nes.common.events.messages;

import com.jsb.nes.common.events.Event;

import java.util.function.BiConsumer;
import java.util.function.Function;

public class LoadCartridgeEvent extends Event {

    // Mapped to high CPU memory
    public final Function<Integer, Byte> prgRead;
    public final BiConsumer<Integer, Byte> prgWrite;

    // Mapped to low PPU memory
    public final Function<Integer, Byte> chrRead;
    public final BiConsumer<Integer, Byte> chrWrite;

    public LoadCartridgeEvent(Function<Integer, Byte> prgRead, BiConsumer<Integer, Byte> prgWrite,
                              Function<Integer, Byte> chrRead, BiConsumer<Integer, Byte> chrWrite) {

        this.prgRead = prgRead;
        this.prgWrite = prgWrite;
        this.chrRead = chrRead;
        this.chrWrite = chrWrite;
    }
}
