package com.jsb.nes.common.events.messages;

import com.jsb.nes.ppu.NameTableMirror;

public class SetMirroringEvent extends com.jsb.nes.common.events.Event {
    public NameTableMirror mirroring;

    public SetMirroringEvent(NameTableMirror mirroring) {
        this.mirroring = mirroring;
    }
}
