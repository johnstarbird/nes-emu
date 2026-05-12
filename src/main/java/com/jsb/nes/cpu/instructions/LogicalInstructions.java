package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.Register;
import com.jsb.nes.cpu.register.StatusRegister;

/**
 * I've grouped the instructions more or less by function to keep the files manageable.
 * This class includes logical instructions:
 *  - Boolean instructions:  AND, BIT, EOR, ORA
 *  - Bit shifts: ASL, LSR, ROL, ROR
 */
public class LogicalInstructions extends BaseInstructions {
    // AND Memory with Accumulator
    public static void andAction(ExecutionContext context) {
        Register regA = context.registers.getA();
        int result = regA.get() & context.getData();
        regA.set(result);
        updateNegativeAndZero(context, result);
    }

    // Arithmetic Shift Left One Bit (Memory or Accumulator)
    public static void aslAction(ExecutionContext context) {
        int result = context.getData() << 1;
        context.registers.getStatus().setCarry((result & OVERFLOW_BIT) != 0);
        result &= BYTE_MASK;
        context.setData(result);
        updateNegativeAndZero(context, result);
    }

    // Logical AND Bits in Memory with Accumulator
    public static void bitAction(ExecutionContext context) {
        int data = context.getData();
        int result = context.registers.getA().get() & data;
        StatusRegister status = context.registers.getStatus();

        status.setZero(result == 0);
        status.setOverflow((data & BIT_6) != 0);
        status.setNegative((data & BIT_7) != 0);
    }

    // Exclusive-OR Memory with Accumulator
    public static void eorAction(ExecutionContext context) {
        Register regA = context.registers.getA();
        int result = regA.get() ^ context.getData();
        updateNegativeAndZero(context, result);
        regA.set(result);
    }

    // Shift right (memory or accumulator)
    // High bit gets 0, low bit shifts into Carry flag
    public static void lsrAction(ExecutionContext context) {
        int data = context.getData();
        context.registers.getStatus().setCarry((data & 0x01) != 0);
        data >>= 1;
        context.setData(data);
        updateNegativeAndZero(context, data);
    }

    // Logical OR memory with Accumulator
    public static void oraAction(ExecutionContext context) {
        Register regA = context.registers.getA();
        int result = regA.get() | context.getData();
        regA.set(result);
        updateNegativeAndZero(context, result);
    }

    // Rotate left through the carry bit
    public static void rolAction(ExecutionContext context) {
        int data = context.getData() << 1;
        data |= context.registers.getStatus().getCarry();
        context.registers.getStatus().setCarry((data & OVERFLOW_BIT) != 0);
        data &= BYTE_MASK;
        context.setData(data);
        updateNegativeAndZero(context, data);
    }

    // Rotate right through the carry bit
    public static void rorAction(ExecutionContext context) {
        int data = context.getData();
        if (context.registers.getStatus().isCarry()) {
            data |= OVERFLOW_BIT;
        }
        context.registers.getStatus().setCarry((data & 0x01) != 0);
        data >>= 1;
        context.setData(data);
        updateNegativeAndZero(context, data);
    }

}
