package com.jsb.nes.cpu;

import com.jsb.nes.cpu.instructions.ArithmeticInstructions;
import com.jsb.nes.cpu.instructions.BranchInstructions;
import com.jsb.nes.cpu.instructions.LogicalInstructions;
import com.jsb.nes.cpu.instructions.RegisterInstructions;
import com.jsb.nes.cpu.instructions.StatusInstructions;

import java.util.function.Consumer;

public enum Instruction {
    ADC(ArithmeticInstructions::adcAction), // Add Memory to Accumulator with Carry
    AND(LogicalInstructions::andAction),    // AND Memory with Accumulator
    ASL(LogicalInstructions::aslAction),    // Shift left One Bit (Memory or Accumulator)  C <- Data <- 0
    BCC(BranchInstructions::bccAction),     // Branch on Carry Clear
    BCS(BranchInstructions::bcsAction),     // Branch on Carry Set
    BEQ(BranchInstructions::beqAction),     // Branch on Zero (i.e. comparison result equal)
    BIT(LogicalInstructions::bitAction),    // Logical AND Bits in Memory with Accumulator
    BMI(BranchInstructions::bmiAction),     // Branch on result Negative (Minus)
    BNE(BranchInstructions::bneAction),     // Branch on Not Zero (i.e. comparison result unequal)
    BPL(BranchInstructions::bplAction),     // Branch on result Positive (Plus)
    BRK(Instruction::noAction),             // Force software interrupt
    BVC(BranchInstructions::bvcAction),     // Branch on Overflow clear
    BVS(BranchInstructions::bvsAction),     // Branch on Overflow set
    CLC(StatusInstructions::clcAction),     // Clear Carry flag
    CLD(StatusInstructions::cldAction),     // Clear Decimal flag
    CLI(StatusInstructions::cliAction),     // Clear Interrupt Disable flag
    CLV(StatusInstructions::clvAction),     // Clear Overflow flag
    CMP(ArithmeticInstructions::cmpAction), // Compare to accumulator
    CPX(ArithmeticInstructions::cpxAction), // Compare to X register
    CPY(ArithmeticInstructions::cpyAction), // Compare to Y register
    DEC(ArithmeticInstructions::decAction), // Decrement memory
    DEX(ArithmeticInstructions::dexAction), // Decrement X register
    DEY(ArithmeticInstructions::deyAction), // Decrement Y register
    EOR(LogicalInstructions::eorAction),    // Exclusive-OR Memory with Accumulator
    INC(ArithmeticInstructions::incAction), // Increment memory
    INX(ArithmeticInstructions::inxAction), // Increment X register
    INY(ArithmeticInstructions::inyAction), // Increment Y register
    JMP(Instruction::noAction),             // Jump
    JSR(Instruction::noAction),             // Jump to Subroutine
    LDA(RegisterInstructions::ldaAction),   // Load Accumulator
    LDX(RegisterInstructions::ldxAction),   // Load X Register
    LDY(RegisterInstructions::ldyAction),   // Load Y Register
    LSR(LogicalInstructions::lsrAction),    // Shift right (memory or accumulator)  0 -> Data -> C
    NOP(Instruction::noAction),             // Twiddle our electronic thumbs
    ORA(LogicalInstructions::oraAction),    // Logical OR memory with Accumulator
    PHA(RegisterInstructions::phaAction),   // Push Accumulator to stack
    PHP(RegisterInstructions::phpAction),   // Push Processor Status to stack
    PLA(RegisterInstructions::plaAction),   // Pull Accumulator of off stack
    PLP(RegisterInstructions::plpAction),   // Pull Processor Status off of stack
    ROL(LogicalInstructions::rolAction),    // Rotate left through the carry bit  C <- Data <- C
    ROR(LogicalInstructions::rorAction),    // Rotate right through the carry bit  C -> Data -> C
    RTI(Instruction::noAction),             // Return from interrupt
    RTS(Instruction::noAction),             // Return from subroutine
    SBC(ArithmeticInstructions::sbcAction), // Subtract from Accumulator with borrow
    SEC(StatusInstructions::secAction),     // Set carry flag
    SED(StatusInstructions::sedAction),     // Set decimal flag
    SEI(StatusInstructions::seiAction),     // Set interrupt disable flag
    STA(RegisterInstructions::staAction),   // Store Accumulator
    STX(RegisterInstructions::stxAction),   // Store X register
    STY(RegisterInstructions::styAction),   // Store Y register
    TAX(RegisterInstructions::taxAction),   // Transfer Accumulator to X register
    TAY(RegisterInstructions::tayAction),   // Transfer Accumulator to Y register
    TSX(RegisterInstructions::tsxAction),   // Transfer Stack Pointer to X register
    TXA(RegisterInstructions::txaAction),   // Transfer X register to Accumulator
    TXS(RegisterInstructions::txsAction),   // Transfer X register to Stack Pointer
    TYA(RegisterInstructions::tyaAction)    // Transfer Y register to Accumulator
    ;

    final Consumer<ExecutionContext> actionMethod;

    Instruction(Consumer<ExecutionContext> actionMethod) {
        this.actionMethod = actionMethod;
    }

    public void action(ExecutionContext context) {
        actionMethod.accept(context);
    }

    static void noAction(ExecutionContext context) {
        // Some instructions are handled entirely by their FSMs, and never get called.
        // Those instructions can use this action method.  Also NOP.
    }
}
