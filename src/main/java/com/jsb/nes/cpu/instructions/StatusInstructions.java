package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.ExecutionContext;

/**
 * I've grouped the instructions more or less by function to keep the files manageable.
 * This class includes instructions that set and clear status bits
 * Includes: SEC, SED, SEI, CLC, CLD, CLI, CLV
 */
public class StatusInstructions extends BaseInstructions {
    // Clear Carry flag
    public static void clcAction(ExecutionContext context) {
        context.registers.getStatus().setCarry(false);
    }

    // Clear Decimal flag
    public static void cldAction(ExecutionContext context) {
        context.registers.getStatus().setDecimal(false);
    }

    // Clear Interrupt Disable flag
    public static void cliAction(ExecutionContext context) {
        context.registers.getStatus().setInterruptDisable(false);
    }

    // Clear Overflow flag
    public static void clvAction(ExecutionContext context) {
        context.registers.getStatus().setOverflow(false);
    }

    // Set carry flag
    public static void secAction(ExecutionContext context) {
        context.registers.getStatus().setCarry(true);
    }

    // Set decimal flag
    public static void sedAction(ExecutionContext context) {
        context.registers.getStatus().setDecimal(true);
    }

    // Set interrupt disable flag
    public static void seiAction(ExecutionContext context) {
        context.registers.getStatus().setInterruptDisable(true);
    }
}
