package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import jakarta.inject.Inject;

import java.util.function.Consumer;

public class ExecutionContext {

    public boolean executionDone;

    public ExecutionFsm currentExecutionFsm;
    public Consumer<ExecutionContext> action;   // Do the opcode logic

    private int indirectAddressLow;      // Occasionally used pointer to the base address, low byte
    private int indirectAddressHigh;     // ...high byte
    private int baseAddressLow;          // Address containing a pointer to the effective address, low byte
    private int baseAddressHigh;         // ...high byte
    private int effectiveAddressLow;     // Actual address to read/write the data, low byte
    private int effectiveAddressHigh;    // ...high byte
    private int data;                    // Internal data register
    public boolean pageCross;           // A page boundary was crossed while computing the effective address

    public boolean branchTaken;         // Set by instruction logic to indicate that the branch should be taken
    public byte branchOffset;           // +/- offset to PC that branch takes

    public boolean nmiPending;
    public boolean irqPending;
    public Interrupt currentInterrupt;

    // These are for debugging.  If we're not debugging, the contents will be irrelevant
    public long cycleCount;
    public int dbgA, dbgX, dbgY, dbgSp, dbgStatus, dbgPc;
    public int dbgOpcode, dbgPlus1, dbgPlus2;
    public int dbgEffectiveAddress;

    /*
     * Instructions also have access to the most intimate parts of the CPU.
     */
    public final CpuRegisters registers;
    public final CpuMemory memory;

    // Other dependencies
    final public ByteUtil byteUtil;

    /**
     * Constructor
     * @param registers CPU registers
     * @param memory Main memory
     */
    @Inject
    public ExecutionContext(CpuRegisters registers, CpuMemory memory, ByteUtil byteUtil) {
        this.registers = registers;
        this.memory = memory;
        this.byteUtil = byteUtil;

        this.executionDone = true;  // To prime the state machine for the first cycle.
    }

    /**
     * Clear the context for the next instruction.
     */
    public void clear() {
        action = null;
        executionDone = false;
        currentInterrupt = Interrupt.NONE;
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

    /*
     * Getters and setters.  We store the data as ints for sign safety, but they are often
     * accessed as signed or unsigned bytes.  Getters and setters are required to ensure
     * that the types are as expected and there's no overflow.
     */

    public int getIndirectAddressLow() {
        return indirectAddressLow;
    }

    public void setIndirectAddressLow(int indirectAddressLow) {
        this.indirectAddressLow = byteUtil.toUInt(indirectAddressLow);
    }

    public int getIndirectAddressHigh() {
        return indirectAddressHigh;
    }

    public void setIndirectAddressHigh(int indirectAddressHigh) {
        this.indirectAddressHigh = byteUtil.toUInt(indirectAddressHigh);
    }

    public int getBaseAddressLow() {
        return baseAddressLow;
    }

    public void setBaseAddressLow(int baseAddressLow) {
        this.baseAddressLow = byteUtil.toUInt(baseAddressLow);
    }

    public int getBaseAddressHigh() {
        return baseAddressHigh;
    }

    public void setBaseAddressHigh(int baseAddressHigh) {
        this.baseAddressHigh = byteUtil.toUInt(baseAddressHigh);
    }

    public int getEffectiveAddressLow() {
        return effectiveAddressLow;
    }

    public void setEffectiveAddressLow(int effectiveAddressLow) {
        this.effectiveAddressLow = byteUtil.toUInt(effectiveAddressLow);
    }

    public int getEffectiveAddressHigh() {
        return effectiveAddressHigh;
    }

    public void setEffectiveAddressHigh(int effectiveAddressHigh) {
        this.effectiveAddressHigh = byteUtil.toUInt(effectiveAddressHigh);
    }

    public int getData() {
        return data;
    }

    public byte getDataAsByte() {
        return (byte) data;
    }

    public void setData(int data) {
        this.data = byteUtil.toUInt(data);
    }
}
