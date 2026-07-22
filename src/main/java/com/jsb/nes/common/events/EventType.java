package com.jsb.nes.common.events;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * System-wide event mechanism.  Each event type maintains a map of handlers.  When an
 * event is triggered, it sends that event to all listeners.
 */
public enum EventType implements Messenger<Event> {
    /* =============
     * SYSTEM EVENTS
       =============*/

    // Reset button is pressed.  Technically not the same as power-off.
    NES_RESET,

    // Emulator is paused
    NES_PAUSE,

    // Emulator is resumed
    NES_RESUME,

    // Emulator should exit
    NES_EXIT,

    /* ================
     * CARTRIDGE EVENTS
       ================*/

    // Cartridge is loaded.  Technically should only happen at power-on, but this is an emulator,
    // and we can do what we want.  Read the cartridge data and initialize the mapper.
    LOAD_CARTRIDGE,

    // Cartridge has changed the type of mirroring the PPU should use
    SET_MIRRORING,

    /* ==========
     * CPU EVENTS
       ==========*/

    /* ==========
     * PPU EVENTS
       ==========*/

    // PPU has just started vertical blank.  This will trigger an NMI on the CPU if the
    // PPUCTRL register has VBlank NMI enabled.
    VBLANK,

    // The scroll parameters have just been updated.  The next scanline should adjust
    // to accommodate them.
    SCROLL_UPDATE,

    /* ==============
     * OAM DMA EVENTS
       ==============*/

    // Notifications that DMA for OAM has started and finished.
    OAM_DMA_STARTED,
    OAM_DMA_FINISHED,
    ;

    final Map<Entity, Consumer<Event>> handlers = new HashMap<>();

    @Override
    public void listen(Entity listener, Consumer<Event> handler) {
        handlers.put(listener, handler);
    }

    @Override
    public void notify(Event event) {
        event.eventType = this;
        handlers.forEach((listener, handler) -> handler.accept(event));
    }
}
