package com.jsb.nes.cpu;

import java.util.function.Consumer;

public class ExecutionContext {

    boolean executionDone;

    public Consumer<ExecutionContext> action;   // Do the opcode logic

    public int indirectAddressLow;      // Occasionally used pointer to the base address, low byte
    public int indirectAddressHigh;     // ...high byte
    public int baseAddressLow;          // Address containing a pointer to the effective address, low byte
    public int baseAddressHigh;         // ...high byte
    public int effectiveAddressLow;     // Actual address to read/write the data, low byte
    public int effectiveAddressHigh;    // ...high byte
    public int data;                    // Internal data register
    public boolean pageCross;           // A page boundary was crossed while computing the effective address

    public boolean branchTaken;         // Set by instruction logic to indicate that the branch should be taken
    public byte branchOffset;           // +/- offset to PC that branch takes

    public boolean nmiPending;
    public boolean irqPending;
    public Interrupt currentInterrupt;  // Can be hijacked by other interrupts

    /*
     * Instructions also have access to the most intimate parts of the CPU.
     */
    public final CpuRegisters registers;
    public final CpuMemory memory;

    /**
     * Constructor
     * @param registers CPU registers
     * @param memory Main memory
     */
    public ExecutionContext(CpuRegisters registers, CpuMemory memory) {
        this.registers = registers;
        this.memory = memory;
    }

    /**
     * Clear the context for the next instruction.  Don't touch the interrupt flags,
     * because they may need to persist.
     */
    public void clear() {
        action = null;
        executionDone = false;
        indirectAddressLow = 0;
        indirectAddressHigh = 0;
        baseAddressLow = 0;
        baseAddressHigh = 0;
        effectiveAddressLow = 0;
        effectiveAddressHigh = 0;
        data = 0;
        pageCross = false;
    }

    /**
     * Convenience method for getting the full indirect address
     */
    public int getIndirectAddress() {
        return (indirectAddressHigh << 8) | indirectAddressLow;
    }

    /**
     * Convenience method for getting the full base address
     */
    public int getBaseAddress() {
        return (baseAddressHigh << 8) | baseAddressLow;
    }

    /**
     * Convenience method for getting the full effective address
     */
    public int getEffectiveAddress() {
        return (effectiveAddressHigh << 8) | effectiveAddressLow;
    }
}
