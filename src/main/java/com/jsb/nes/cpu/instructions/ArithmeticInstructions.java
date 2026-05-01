package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.Register;
import com.jsb.nes.cpu.register.StatusRegister;

/**
 * I've grouped the instructions more or less by function to keep the files manageable.
 * This class includes arithmetic instructions:
 * - Arithmetic:  ADC, SBC
 * - Mathematical comparison: CMP, CPX, CPY
 * - Increment/Decrement INC, INX, INY, DEC, DEX, DEY
 */

public class ArithmeticInstructions extends BaseInstructions {
    // Add Memory to Accumulator with Carry
    public static void adcAction(ExecutionContext context) {
        addToAccumulator(context, context.getData());
    }

    // Compare to accumulator
    public static void cmpAction(ExecutionContext context) {
        compare(context, context.registers.getA().get());
    }

    // Compare to X register
    public static void cpxAction(ExecutionContext context) {
        compare(context, context.registers.getX().get());
    }

    // Compare to Y register
    public static void cpyAction(ExecutionContext context) {
        compare(context, context.registers.getY().get());
    }

    // Decrement memory
    public static void decAction(ExecutionContext context) {
        int data = (context.getData() - 1) & BYTE_MASK;
        updateNegativeAndZero(context, data);
        context.setData(data);
    }

    // Decrement X register
    public static void dexAction(ExecutionContext context) {
        Register regX = context.registers.getX();
        int data = (regX.get() - 1) & BYTE_MASK;
        updateNegativeAndZero(context, data);
        regX.set(data);
    }

    // Decrement Y register
    public static void deyAction(ExecutionContext context) {
        Register regY = context.registers.getY();
        int data = (regY.get() - 1) & BYTE_MASK;
        updateNegativeAndZero(context, data);
        regY.set(data);
    }

    // Increment memory
    public static void incAction(ExecutionContext context) {
        int data = (context.getData() + 1) & BYTE_MASK;
        updateNegativeAndZero(context, data);
        context.setData(data);
    }

    // Increment X register
    public static void inxAction(ExecutionContext context) {
        Register regX = context.registers.getX();
        int data = (regX.get() + 1) & BYTE_MASK;
        updateNegativeAndZero(context, data);
        regX.set(data);
    }

    // Increment Y register
    public static void inyAction(ExecutionContext context) {
        Register regY = context.registers.getY();
        int data = (regY.get() + 1) & BYTE_MASK;
        updateNegativeAndZero(context, data);
        regY.set(data);
    }


    // Subtract from Accumulator with borrow
    public static void sbcAction(ExecutionContext context) {
        // A bit of a cheat, but that's how it actually works in hardware
        addToAccumulator(context, ~context.getData() & BYTE_MASK);
    }


    /*
     * Common helper methods
     */
    private static void addToAccumulator(ExecutionContext context, int addend) {
        Register regA = context.registers.getA();
        StatusRegister status = context.registers.getStatus();
        int oldValue = regA.get();
        int sum = oldValue + addend + status.getCarry();
        int newValue = sum & BYTE_MASK;
        regA.set(newValue);

        boolean isNegative = (newValue & 0x80) != 0;
        boolean wasNegative = (oldValue & 0x80) != 0;
        boolean addsNegative = (addend & 0x80) != 0;

        status.setCarry((sum & OVERFLOW_BIT) != 0);            // Overflowed into next bit
        status.setNegative(isNegative);     // If sign flag (bit 7) is set
        status.setZero(newValue == 0);
        status.setOverflow((wasNegative && addsNegative && !isNegative)
                || (!wasNegative && !addsNegative && isNegative));
    }

    /**
     * Perform a comparison between the given register value and the given data.
     * We don't need to return anything; just set the resulting status flags.
     * @param context The execution context.
     * @param register The value from the register of interest.
     */
    private static void compare(ExecutionContext context, int register) {
        int data = context.getData();
        StatusRegister status = context.registers.getStatus();
        status.setNegative(((register - data) & BIT_7) != 0);
        status.setZero(register == data);
        status.setCarry(register >= data);

    }
}
