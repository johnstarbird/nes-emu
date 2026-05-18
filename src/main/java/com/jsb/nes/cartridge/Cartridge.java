package com.jsb.nes.cartridge;

import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.LoadCartridgeEvent;
import jakarta.inject.Inject;

import java.io.DataInputStream;

import static com.jsb.nes.cartridge.CartridgeHeader.*;
import static com.jsb.nes.cartridge.CartridgeHeader.flags6BitFields;
import static com.jsb.nes.cartridge.CartridgeHeader.flags7BitFields;

public class Cartridge {

    @Inject private CartridgeReader cartridgeReader;

    private int mapperId;

    public void load(DataInputStream stream) {
        CartridgeContent content = cartridgeReader.read(stream);
        CartridgeContent.HeaderData headerData = content.headerData();

        mapperId = flags7BitFields.fromField(Flags7.MAPPER_ID_HIGH_NYBBLE, headerData.flags7()) << 4
                | flags6BitFields.fromField(Flags6.MAPPER_ID_LOW_NYBBLE, headerData.flags6());
        Mapper mapper = Mappers.getMapper(mapperId);
        mapper.load(content.prgRomData(), content.chrRomData());

        LoadCartridgeEvent event = new LoadCartridgeEvent(
                mapper::prgRead, mapper::prgWrite, mapper::chrRead, mapper::chrWrite);
        EventType.LOAD_CARTRIDGE.notify(event);
    }
}
