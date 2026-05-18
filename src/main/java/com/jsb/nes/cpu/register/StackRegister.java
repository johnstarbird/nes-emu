package com.jsb.nes.cpu.register;

import com.jsb.nes.common.Register8;

/**
 * Special handling for SP, so the caller doesn't have to worry about maintaining
 * it correctly.
 */
public class StackRegister extends Register8 {
    public static final int STACK_START = 0x100;
    private static final int SP_INIT_VALUE = 0xFF;

    public StackRegister() {
        set(SP_INIT_VALUE);
    }

    /**
     * Convenience method to return the actual stack pointer address, instead of
     * just its 8-bit value
     *
     * @return The address the SP points to.
     */
    public int getAddress() {
        return STACK_START + get();
    }

    /**
     * Convenience method to increment the stack pointer address then return it.
     * Used when popping a value off the stack
     *
     * @return The stack pointer after incrementing.
     */
    public int getAddressWithIncrement() {
        increment();
        return getAddress();
    }

    /**
     * Convenience method to decrement the stack pointer address, but return the
     * initial value. Used when pushing a value onto the stack
     *
     * @return The stack pointer before decrementing.
     */
    public int getAddressThenDecrement() {
        int address = getAddress();
        decrement();
        return address;
    }
}
