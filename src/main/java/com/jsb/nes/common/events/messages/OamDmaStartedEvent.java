package com.jsb.nes.common.events.messages;

import com.jsb.nes.common.events.Event;

public class OamDmaStartedEvent extends Event {

    // The page in CPU memory that needs to be transferred to OAM
    public int page;
}
