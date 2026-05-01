package com.jsb.nes.cpu;

public enum Interrupt {
    NONE(0x0000),   // Indicates that no interrupt is occurring
    NMI(0xFFFA),    // Non-maskable interrupt.
    RES(0xFFFC),    // Hardware reset.  We aren't emulating that.
    IRQ(0xFFFE),    // Hardware interrupt request, maskable.
    BRK(0xFFFE)     // Software interrupt.
    ;

    private final int vector;

    Interrupt(int interruptVector) {
        this.vector = interruptVector;
    }

    public int getVector() {
        return vector;
    }
}
