package com.jsb.nes.common.events;

import java.util.function.Consumer;

public interface Messenger<E extends Event> {

    void listen(Entity owner, Consumer<E> handler);

    void notify(E event);

}
