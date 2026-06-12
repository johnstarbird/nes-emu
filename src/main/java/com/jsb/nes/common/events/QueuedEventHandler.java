package com.jsb.nes.common.events;

import jakarta.inject.Singleton;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

@Singleton
public class QueuedEventHandler {
    private final Queue<Event> eventQueue = new ConcurrentLinkedQueue<>();

    /**
     * Resend all pending events.  This method may only be called from the NES system thread.
     */
    public void resendEvents() {
        eventQueue.forEach(event -> event.eventType.notify(event));
    }

    /**
     * Enqueue an event from a non-NES thread; typically the main JavaFX UI thread.
     * @param eventType The type of event being sent
     * @param event The event descriptor
     */
    public void notify(EventType eventType, Event event) {
        event.eventType = eventType;
        eventQueue.offer(event);
    }
}
