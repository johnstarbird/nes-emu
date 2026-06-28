package com.jsb.nes.controller;

/**
 * The buttons for a standard controller.  The order is the order that the controller reports
 * them in, so don't change it.
 */
public enum ControllerButton {
    A,
    B,
    SELECT,
    START,
    UP,
    DOWN,
    LEFT,
    RIGHT,
    END_OF_BUTTON_LIST
    ;

    private ControllerButton next;

    static {
        A.next = B;
        B.next = SELECT;
        SELECT.next = START;
        START.next = UP;
        UP.next = DOWN;
        DOWN.next = LEFT;
        LEFT.next = RIGHT;
        RIGHT.next = END_OF_BUTTON_LIST;
        END_OF_BUTTON_LIST.next = END_OF_BUTTON_LIST;
    }

    public ControllerButton getNext() {
        return next;
    }

    public static ControllerButton getFirst() {
        return A;
    }
}
