package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.Register;

public class FsmUtil {

    /**
     * Idle for a cycle.
     * @param context Execution context
     */
    void nop(ExecutionContext context) {

    }

    /**
     * Retrieve the next byte that the PC is currently pointing to,
     * then bump the PC.
     * @param context Execution context
     * @return Value at the address of the PC.
     */
    int pcNextByte(ExecutionContext context) {
        int value = context.memory.read(context.registers.getPc().get()) & 0xFF;
        context.registers.getPc().increment();
        return value;
    }

    /**
     * Set the low byte of the base address, indexed by the given register.  If there's an overflow,
     * set the page-cross flag.  Note that zero-page operations will just wrap, and the page-cross
     * flag can be ignored.
     * @param context Execution context
     * @param addrLow Low byte of base address before indexing
     * @param index Register used to index the address value
     */
    void setBaseAddressLowIndexed(ExecutionContext context, int addrLow, Register index) {
        int indexedAddress = addrLow + index.get();
        context.pageCross = indexedAddress > 0xFF;
        context.baseAddressLow = indexedAddress & 0xFF;
    }

    /**
     * Set the high byte of the base address, carrying the overflow if there is one.
     * @param context Execution context
     * @param addrHigh High byte of the base address
     */
    void setBaseAddressHigh(ExecutionContext context, int addrHigh) {
        context.baseAddressHigh = addrHigh + (context.pageCross ? 1 : 0);
    }

    /**
     * Set the low byte of the effective address, indexed by the given register.  If there's an overflow,
     * set the page-cross flag.  Note that zero-page operations will just wrap, and the page-cross
     * flag can be ignored.
     * @param context Execution context
     * @param addrLow Low byte of effective address before indexing
     * @param index Register used to index the address value
     */
    void setEffectiveAddressLowIndexed(ExecutionContext context, int addrLow, Register index) {
        int indexedAddress = addrLow + index.get();
        context.pageCross = indexedAddress > 0xFF;
        context.effectiveAddressLow = indexedAddress & 0xFF;
    }

    /**
     * Set the high byte of the effective address, carrying the overflow if there is one.
     * @param context Execution context
     * @param addrHigh High byte of the effective address
     */
    void setEffectiveAddressHigh(ExecutionContext context, int addrHigh) {
        context.effectiveAddressHigh = addrHigh + (context.pageCross ? 1 : 0);
    }

    /**
     * Convenience method to push a value onto the stack
     * @param context Execution context
     * @param value Value to push onto stack
     */
    void pushToStack(ExecutionContext context, int value) {
        context.memory.write(context.registers.getSp().getAddressThenDecrement(), (byte) value);
    }

    /**
     * Convenience method to pop the top value from the stack (technically the bottom value,
     * as the stack grows downward)
     * @param context Execution context
     * @return The value from the stack
     */
    int pullFromStack(ExecutionContext context) {
        return context.memory.read(context.registers.getSp().getAddressWithIncrement()) & 0xFF;
    }

}
