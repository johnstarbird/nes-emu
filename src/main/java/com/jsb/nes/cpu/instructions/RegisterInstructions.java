package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.ExecutionContext;

import static com.jsb.nes.cpu.register.StatusRegister.FLAG_1;
import static com.jsb.nes.cpu.register.StatusRegister.FLAG_B;

/**
 * I've grouped the instructions more or less by function to keep the files manageable.
 * This class includes instructions that move contents among registers and memory:
 *  - Load/Store:  LDA, LDX, LDY, STA, STX, STY
 *  - Transfer: TAX, TAY, TSX, TXA, TXS, TYA
 *  - Stack operations: PHA, PHP, PLA, PLP
 */
public class RegisterInstructions extends BaseInstructions {
    // Load Accumulator
    public static void ldaAction(ExecutionContext context) {
        int data = context.getData();
        context.registers.getA().set(data);
        updateNegativeAndZero(context, data);
    }

    // Load X Register
    public static void ldxAction(ExecutionContext context) {
        int data = context.getData();
        context.registers.getX().set(data);
        updateNegativeAndZero(context, data);
    }

    // Load Y Register
    public static void ldyAction(ExecutionContext context) {
        int data = context.getData();
        context.registers.getY().set(data);
        updateNegativeAndZero(context, data);
    }

    // Push Accumulator to stack
    public static void phaAction(ExecutionContext context) {
        context.setData(context.registers.getA().get());
    }

    // Push Processor Status to stack
    // Remember that the B and 1 flags are always set when the flags are pushed by
    // an instruction (as opposed to an interrupt)
    public static void phpAction(ExecutionContext context) {
        context.setData(context.registers.getStatus().get() | FLAG_B | FLAG_1);
    }

    // Pull Accumulator of off stack
    public static void plaAction(ExecutionContext context) {
        int data = context.getData();
        context.registers.getA().set(data);
        updateNegativeAndZero(context, data);
    }

    // Pull Processor Status off of stack
    // Note that the 1 and B flags are ignored.
    public static void plpAction(ExecutionContext context) {
        context.registers.getStatus().set(context.getData() & ~(FLAG_B | FLAG_1) & BYTE_MASK);
    }

    // Store Accumulator
    public static void staAction(ExecutionContext context) {
        context.setData(context.registers.getA().get());
    }

    // Store X register
    public static void stxAction(ExecutionContext context) {
        context.setData(context.registers.getX().get());
    }

    // Store Y register
    public static void styAction(ExecutionContext context) {
        context.setData(context.registers.getY().get());
    }

    // Transfer Accumulator to X register
    public static void taxAction(ExecutionContext context) {
        int result = context.registers.getA().get();
        context.registers.getX().set(result);
        updateNegativeAndZero(context, result);
    }

    // Transfer Accumulator to Y register
    public static void tayAction(ExecutionContext context) {
        int result = context.registers.getA().get();
        context.registers.getY().set(result);
        updateNegativeAndZero(context, result);
    }

    // Transfer Stack Pointer to X register
    public static void tsxAction(ExecutionContext context) {
        int result = context.registers.getSp().get();
        context.registers.getX().set(result);
        updateNegativeAndZero(context, result);
    }

    // Transfer X register to Accumulator
    public static void txaAction(ExecutionContext context) {
        int result = context.registers.getX().get();
        context.registers.getA().set(result);
        updateNegativeAndZero(context, result);
    }

    // Transfer X register to Stack Pointer
    public static void txsAction(ExecutionContext context) {
        int result = context.registers.getX().get();
        context.registers.getSp().set(result);
    }

    // Transfer Y register to Accumulator
    public static void tyaAction(ExecutionContext context) {
        int result = context.registers.getY().get();
        context.registers.getA().set(result);
        updateNegativeAndZero(context, result);
    }
}
