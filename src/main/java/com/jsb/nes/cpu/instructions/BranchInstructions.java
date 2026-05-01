package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.ExecutionContext;

/**
 * I've grouped the instructions more or less by function to keep the files manageable.
 * This class includes branch instructions:
 *  - Conditional: BCC, BCS, BEQ, BMI, BNE, BPL, BVC, BVS
 *  - Unconditional JMP, JSR, RTS, and RTI are handled completely by FSM and not included here.
 */
public class BranchInstructions extends BaseInstructions {
    // Branch on Carry Clear
    public static void bccAction(ExecutionContext context) {
        context.branchTaken = !context.registers.getStatus().isCarry();
    }

    // Branch on Carry Set
    public static void bcsAction(ExecutionContext context) {
        context.branchTaken = context.registers.getStatus().isCarry();
    }

    // Branch on Zero (i.e. comparison result equal)
    public static void beqAction(ExecutionContext context) {
        context.branchTaken = context.registers.getStatus().isZero();
    }

    // Branch on result Negative (Minus)
    public static void bmiAction(ExecutionContext context) {
        context.branchTaken = context.registers.getStatus().isNegative();
    }

    // Branch on Not Zero (i.e. comparison result unequal)
    public static void bneAction(ExecutionContext context) {
        context.branchTaken = !context.registers.getStatus().isZero();
    }

    // Branch on result Positive (Plus)
    public static void bplAction(ExecutionContext context) {
        context.branchTaken = !context.registers.getStatus().isNegative();
    }

    // Branch on Overflow clear
    public static void bvcAction(ExecutionContext context) {
        context.branchTaken = !context.registers.getStatus().isOverflow();
    }

    // Branch on Overflow set
    public static void bvsAction(ExecutionContext context) {
        context.branchTaken = context.registers.getStatus().isOverflow();
    }

}
