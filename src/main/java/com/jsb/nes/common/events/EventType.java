package com.jsb.nes.common.events;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * System-wide event mechanism.  Each event type maintains a map of handlers.  When an
 * event is triggered, it sends that event to all listeners.
 */
public enum EventType implements Messenger<Event> {
    RESET,
    LOAD_CARTRIDGE
    ;

    final Map<Entity, Consumer<Event>> handlers = new HashMap<>();

    @Override
    public void listen(Entity owner, Consumer<Event> handler) {
        handlers.put(owner, handler);
    }

    @Override
    public void notify(Event event) {
        handlers.forEach((owner, handler) -> handler.accept(event));
    }
}
