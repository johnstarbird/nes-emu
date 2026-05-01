package com.jsb.nes.cpu.register;

public class Register {
    private final int sizeMask;
    private int value = 0;

    /**
     * Constructor
     *
     * @param size Number of bits in the base type.
     */
    public Register(int size) {
        sizeMask = (1 << size) - 1;
    }

    /**
     * Get the value of the register
     *
     * @return Value held by the register
     */
    public int get() {
        return value;
    }

    /**
     * Set the value of the register
     *
     * @param value New value of the register
     */
    public void set(int value) {
        this.value = value & sizeMask;
    }

    /**
     * Increment the value, wrapping it to 0 from max value.
     */
    public void increment() {
        value = (value + 1) & sizeMask;
    }

    /**
     * Decrement the value, wrapping it to max value from 0.
     */
    public void decrement() {
        value = (value - 1) & sizeMask;
    }
}
