package com.jsb.nes.cpu;

public class CpuRegisters {

    public final Register8 a = new Register8();
    public final Register8 x = new Register8();
    public final Register8 y = new Register8();
    public final StackRegister sp = new StackRegister();
    public final Register16 pc = new Register16();
    public final StatusRegister status = new StatusRegister();

    /**
     * Special handling for SP, so the caller doesn't have to worry about maintaining
     * it correctly.
     */
    public static class StackRegister extends Register8 {
        public static final int STACK_START = 0x100;
        private static final int SP_INIT_VALUE = 0xFF;

        public StackRegister() {
            set(SP_INIT_VALUE);
        }

        /**
         * Convenience method to return the actual stack pointer address, instead of
         * just its 8-bit value
         * @return The address the SP points to.
         */
        public int getAddress() {
            return STACK_START + get();
        }

        /**
         * Convenience method to increment the stack pointer address then return it.
         * Used when popping a value off the stack
         * @return The stack pointer after incrementing.
         */
        public int getAddressWithIncrement() {
            increment();
            return getAddress();
        }

        /**
         * Convenience method to decrement the stack pointer address, but return the
         * initial value. Used when pushing a value onto the stack
         * @return The stack pointer before decrementing.
         */
        public int getAddressThenDecrement() {
            int address = getAddress();
            decrement();
            return address;
        }
    }
}
