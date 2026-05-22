package com.jsb.nes.common.events.messages;

import com.jsb.nes.cartridge.CartridgeContent;
import com.jsb.nes.common.events.Event;

import java.util.function.BiConsumer;
import java.util.function.Function;

public class LoadCartridgeEvent extends Event {

    // Cartridge header data
    public CartridgeContent.HeaderData headerData;

    // Mapped to high CPU memory
    public final Function<Integer, Byte> prgRead;
    public final BiConsumer<Integer, Byte> prgWrite;

    // Mapped to low PPU memory
    public final Function<Integer, Integer> chrRead;
    public final BiConsumer<Integer, Integer> chrWrite;

    public LoadCartridgeEvent(CartridgeContent.HeaderData headerData,
                              Function<Integer, Byte> prgRead, BiConsumer<Integer, Byte> prgWrite,
                              Function<Integer, Integer> chrRead, BiConsumer<Integer, Integer> chrWrite) {

        this.headerData = headerData;
        this.prgRead = prgRead;
        this.prgWrite = prgWrite;
        this.chrRead = chrRead;
        this.chrWrite = chrWrite;
    }
}
