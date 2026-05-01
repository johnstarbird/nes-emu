package com.jsb.nes.cpu;

import static com.jsb.nes.cpu.StatusRegister.FLAG_1;
import static com.jsb.nes.cpu.StatusRegister.FLAG_B;

public enum Instruction {
    // Add Memory to Accumulator with Carry
    ADC {
        public void action(ExecutionContext context) {
            addToAccumulator(context, context.getData());
        }
    },

    // AND Memory with Accumulator
    AND {
        public void action(ExecutionContext context) {
            Register regA = context.registers.getA();
            int result = regA.get() & context.getData();
            regA.set(result);
            updateNegativeAndZero(context, result);
        }
    },

    // Arithmetic Shift Left One Bit (Memory or Accumulator)
    ASL {
        public void action(ExecutionContext context) {
            int result = context.getData() << 1;
            context.registers.getStatus().setCarry((result & OVERFLOW_BIT) != 0);
            context.setData(result);
            updateNegativeAndZero(context, result);
        }
    },

    // Branch on Carry Clear
    BCC {
        public void action(ExecutionContext context) {
            context.branchTaken = !context.registers.getStatus().isCarry();
        }
    },

    // Branch on Carry Set
    BCS {
        public void action(ExecutionContext context) {
            context.branchTaken = context.registers.getStatus().isCarry();
        }
    },

    // Branch on Zero (i.e. comparison result equal)
    BEQ {
        public void action(ExecutionContext context) {
            context.branchTaken = context.registers.getStatus().isZero();
        }
    },

    // Logical AND Bits in Memory with Accumulator
    BIT {
        public void action(ExecutionContext context) {
            int result = context.registers.getA().get() & context.getData();
            StatusRegister status = context.registers.getStatus();

            status.setZero(result == 0);
            status.setOverflow((result & BIT_6) != 0);
            status.setNegative((result & BIT_7) != 0);
        }
    },

    // Branch on result Negative (Minus)
    BMI {
        public void action(ExecutionContext context) {
            context.branchTaken = context.registers.getStatus().isNegative();
        }
    },

    // Branch on Not Zero (i.e. comparison result unequal)
    BNE {
        public void action(ExecutionContext context) {
            context.branchTaken = !context.registers.getStatus().isZero();
        }
    },

    // Branch on result Positive (Plus)
    BPL {
        public void action(ExecutionContext context) {
            context.branchTaken = !context.registers.getStatus().isNegative();
        }
    },

    // Force software interrupt
    BRK {
        public void action(ExecutionContext context) {
            // Not called
        }
    },

    // Branch on Overflow clear
    BVC {
        public void action(ExecutionContext context) {
            context.branchTaken = !context.registers.getStatus().isOverflow();
        }
    },

    // Branch on Overflow set
    BVS {
        public void action(ExecutionContext context) {
            context.branchTaken = context.registers.getStatus().isOverflow();
        }
    },

    // Clear Carry flag
    CLC {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setCarry(false);
        }
    },

    // Clear Decimal flag
    CLD {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setDecimal(false);
        }
    },

    // Clear Interrupt Disable flag
    CLI {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setInterruptDisable(false);
        }
    },

    // Clear Overflow flag
    CLV {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setOverflow(false);
        }
    },

    // Compare to accumulator
    CMP {
        public void action(ExecutionContext context) {
            compare(context, context.registers.getA().get());
        }
    },

    // Compare to X register
    CPX {
        public void action(ExecutionContext context) {
            compare(context, context.registers.getX().get());
        }
    },

    // Compare to Y register
    CPY {
        public void action(ExecutionContext context) {
            compare(context, context.registers.getY().get());
        }
    },

    // Decrement memory
    DEC {
        public void action(ExecutionContext context) {
            int data = (context.getData() - 1) & BYTE_MASK;
            updateNegativeAndZero(context, data);
            context.setData(data);
        }
    },

    // Decrement X register
    DEX {
        public void action(ExecutionContext context) {
            Register regX = context.registers.getX();
            int data = (regX.get() - 1) & BYTE_MASK;
            updateNegativeAndZero(context, data);
            regX.set(data);
        }
    },

    // Decrement Y register
    DEY {
        public void action(ExecutionContext context) {
            Register regY = context.registers.getY();
            int data = (regY.get() - 1) & BYTE_MASK;
            updateNegativeAndZero(context, data);
            regY.set(data);
        }
    },

    // Exclusive-OR Memory with Accumulator
    EOR {
        public void action(ExecutionContext context) {
            Register regA = context.registers.getA();
            int result = regA.get() ^ context.getData();
            updateNegativeAndZero(context, result);
            regA.set(result);
        }
    },

    // Increment memory
    INC {
        public void action(ExecutionContext context) {
            int data = (context.getData() + 1) & BYTE_MASK;
            updateNegativeAndZero(context, data);
            context.setData(data);
        }
    },

    // Increment X register
    INX {
        public void action(ExecutionContext context) {
            Register regX = context.registers.getX();
            int data = (regX.get() + 1) & BYTE_MASK;
            updateNegativeAndZero(context, data);
            regX.set(data);
        }
    },

    // Increment Y register
    INY {
        public void action(ExecutionContext context) {
            Register regY = context.registers.getY();
            int data = (regY.get() + 1) & BYTE_MASK;
            updateNegativeAndZero(context, data);
            regY.set(data);
        }
    },

    // Jump
    JMP {
        public void action(ExecutionContext context) {
            // No action
        }
    },

    // Jump to Subroutine
    JSR {
        public void action(ExecutionContext context) {
            // No action
        }
    },

    // Load Accumulator
    LDA {
        public void action(ExecutionContext context) {
            int data = context.getData();
            context.registers.getA().set(data);
            updateNegativeAndZero(context, data);
        }
    },

    // Load X Register
    LDX {
        public void action(ExecutionContext context) {
            int data = context.getData();
            context.registers.getX().set(data);
            updateNegativeAndZero(context, data);
        }
    },

    // Load Y Register
    LDY {
        public void action(ExecutionContext context) {
            int data = context.getData();
            context.registers.getY().set(data);
            updateNegativeAndZero(context, data);
        }
    },

    // Shift right (memory or accumulator)
    // High bit gets 0, low bit shifts into Carry flag
    LSR {
        public void action(ExecutionContext context) {
            int data = context.getData();
            context.registers.getStatus().setCarry((data & 0x01) != 0);
            data >>= 1;
            context.setData(data);
            updateNegativeAndZero(context, data);
        }
    },

    // NOP
    NOP {
        public void action(ExecutionContext context) {
            // Twiddle our electronic thumbs
        }
    },

    // Logical OR memory with Accumulator
    ORA {
        public void action(ExecutionContext context) {
            Register regA = context.registers.getA();
            int result = regA.get() | context.getData();
            regA.set(result);
            updateNegativeAndZero(context, result);
        }
    },

    // Push Accumulator to stack
    PHA {
        public void action(ExecutionContext context) {
            context.setData(context.registers.getA().get());
        }
    },

    // Push Processor Status to stack
    // Remember that the B and 1 flags are always set when the flags are pushed by
    // an instruction (as opposed to an interrupt)
    PHP {
        public void action(ExecutionContext context) {
            context.setData(context.registers.getStatus().get() | FLAG_B | FLAG_1);
        }
    },

    // Pull Accumulator of off stack
    PLA {
        public void action(ExecutionContext context) {
            int data = context.getData();
            context.registers.getA().set(data);
            updateNegativeAndZero(context, data);
        }
    },

    // Pull Processor Status off of stack
    // Note that the 1 and B flags are ignored.
    PLP {
        public void action(ExecutionContext context) {
            context.registers.getStatus().set(context.getData() & ~(FLAG_B | FLAG_1) & BYTE_MASK);
        }
    },

    // Rotate left through the carry bit
    ROL {
        public void action(ExecutionContext context) {
            int data = context.getData() << 1;
            data |= context.registers.getStatus().getCarry();
            context.registers.getStatus().setCarry((data & OVERFLOW_BIT) != 0);
            data &= BYTE_MASK;
            context.setData(data);
            updateNegativeAndZero(context, data);
        }
    },

    // Rotate right through the carry bit
    ROR {
        public void action(ExecutionContext context) {
            int data = context.getData();
            if (context.registers.getStatus().isCarry()) {
                data |= OVERFLOW_BIT;
            }
            context.registers.getStatus().setCarry((data & 0x01) != 0);
            data >>= 1;
            context.setData(data);
            updateNegativeAndZero(context, data);
        }
    },

    // Return from interrupt
    RTI {
        public void action(ExecutionContext context) {
            // Handled entirely by FSM
        }
    },

    // Return from subroutine
    RTS {
        public void action(ExecutionContext context) {
            // Handled entirely by FSM
        }
    },

    // Subtract from Accumulator with borrow
    SBC {
        public void action(ExecutionContext context) {
            // A bit of a cheat, but that's how it actually works in hardware
            addToAccumulator(context, ~context.getData() & BYTE_MASK);
        }
    },

    // Set carry flag
    SEC {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setCarry(true);
        }
    },

    // Set decimal flag
    SED {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setDecimal(true);
        }
    },

    // Set interrupt disable flag
    SEI {
        public void action(ExecutionContext context) {
            context.registers.getStatus().setInterruptDisable(true);
        }
    },

    // Store Accumulator
    STA {
        public void action(ExecutionContext context) {
            context.setData(context.registers.getA().get());
        }
    },

    // Store X register
    STX {
        public void action(ExecutionContext context) {
            context.setData(context.registers.getX().get());
        }
    },

    // Store Y register
    STY {
        public void action(ExecutionContext context) {
            context.setData(context.registers.getY().get());
        }
    },

    // Transfer Accumulator to X register
    TAX {
        public void action(ExecutionContext context) {
            int result = context.registers.getA().get();
            context.registers.getX().set(result);
            updateNegativeAndZero(context, result);
        }
    },

    // Transfer Accumulator to Y register
    TAY {
        public void action(ExecutionContext context) {
            int result = context.registers.getA().get();
            context.registers.getY().set(result);
            updateNegativeAndZero(context, result);
        }

    },

    // Transfer Stack Pointer to X register
    TSX {
        public void action(ExecutionContext context) {
            int result = context.registers.getSp().get();
            context.registers.getX().set(result);
            updateNegativeAndZero(context, result);
        }

    },

    // Transfer X register to Accumulator
    TXA {
        public void action(ExecutionContext context) {
            int result = context.registers.getX().get();
            context.registers.getA().set(result);
            updateNegativeAndZero(context, result);
        }

    },

    // Transfer X register to Stack Pointer
    TXS {
        public void action(ExecutionContext context) {
            int result = context.registers.getX().get();
            context.registers.getSp().set(result);
        }

    },

    // Transfer Y register to Accumulator
    TYA {
        public void action(ExecutionContext context) {
            int result = context.registers.getY().get();
            context.registers.getA().set(result);
            updateNegativeAndZero(context, result);
        }
    }

    ;

    private static final int BIT_6 = 0b0100_0000;
    private static final int BIT_7 = 0b1000_0000;
    private static final int OVERFLOW_BIT = 0x100;    // Bit overflow from low byte, typically indicates a carry
    private static final int BYTE_MASK = 0xFF;

    public void action(ExecutionContext context) {
        // To be overridden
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

    private static void updateNegativeAndZero(ExecutionContext context, int value) {
        StatusRegister status = context.registers.getStatus();
        status.setNegative((value & 0x80) != 0);
        status.setZero(value == 0);
    }
}
