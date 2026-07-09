package com.jsb.nes.common.events.messages;

import com.jsb.nes.common.events.Event;

public class ScrollUpdateEvent extends Event {

    public int oldNametable, newNametable;
    public int oldCoarseX, newCoarseX;
    public int oldCoarseY, newCoarseY;
    public int oldFineX, newFineX;
    public int oldFineY, newFineY;
}
