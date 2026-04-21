package com.jsb.nes.cpu;

import jakarta.inject.Inject;

/**
 * Type of instruction being executed.  This will indicate what states will be
 * executed for a given instruction (or interrupt).
 */
public enum ExecutionType {
    /**
     * Single byte instruction (other than BRK, RTS, and RTI).  They only affect
     * the internal state of the CPU
     */
    SINGLE_BYTE(new ExecutionFsm.SingleByteFsm()),

    /**
     * Immediate addressing instruction.  Data is in the byte following the opcode.
     */
    IMMEDIATE(new ExecutionFsm.ImmediateFsm()),

    /**
     * Zero-page addressing read operation.  The byte following the opcode contains
     * the effective zero-page address of the data.  The X and Y variants use the
     * corresponding index register as an offset from the effective address.
     */
    ZERO_PAGE_READ(new ExecutionFsm.ZeroPageReadFsm()),
    ZERO_PAGE_X_READ(new ExecutionFsm.ZeroPageXReadFsm()),
    ZERO_PAGE_Y_READ(new ExecutionFsm.ZeroPageYReadFsm()),

    /**
     * Absolute addressing read operation.  The two bytes following the opcode contain
     * the effective address of the data, low byte then high.  The X and Y variants use
     * the corresponding index register as an offset from the effective address.
     */
    ABSOLUTE_READ(new ExecutionFsm.AbsoluteReadFsm()),
    ABSOLUTE_X_READ(new ExecutionFsm.AbsoluteXReadFsm()),
    ABSOLUTE_Y_READ(new ExecutionFsm.AbsoluteYReadFsm()),

    /**
     * Also called Indexed Indirect.  Byte following the opcode contains the zero-page base
     * address.  This has the X register added to it (ignoring overflow).  The base address
     * and the following byte (again, ignoring overflow) comprise the effective address to read.
     */
    INDIRECT_X_READ(new ExecutionFsm.IndirectXReadFsm()),

    /**
     * Also called Indirect Indexed.  Byte following the opcode contains the zero-page base
     * address.  The base address and the following byte, plus the Y register value, comprise
     * the effective address to read.
     */
    INDIRECT_Y_READ(new ExecutionFsm.IndirectYReadFsm()),

    /**
     * Zero-page addressing store operation.  The byte following the opcode contains
     * the effective zero-page address of the data.  The X and Y variants use the
     * corresponding index register as an offset from the effective address.
     */
    ZERO_PAGE_STORE(new ExecutionFsm.ZeroPageStoreFsm()),
    ZERO_PAGE_X_STORE(new ExecutionFsm.ZeroPageXStoreFsm()),
    ZERO_PAGE_Y_STORE(new ExecutionFsm.ZeroPageYStoreFsm()),

    /**
     * Absolute addressing store operation.  The two bytes following the opcode contain
     * the effective address of the data, low byte then high.  The X and Y variants use
     * the corresponding index register as an offset from the effective address.
     */
    ABSOLUTE_STORE(new ExecutionFsm.AbsoluteStoreFsm()),
    ABSOLUTE_X_STORE(new ExecutionFsm.AbsoluteXStoreFsm()),
    ABSOLUTE_Y_STORE(new ExecutionFsm.AbsoluteYStoreFsm()),

    /**
     * Also called Indexed Indirect.  Byte following the opcode contains the zero-page base
     * address.  This has the X register added to it (ignoring overflow).  The base address
     * and the following byte (again, ignoring overflow) comprise the effective address to
     * store.  The only opcode that uses this type is STA.
     */
    INDIRECT_X_STORE(new ExecutionFsm.IndirectXStoreFsm()),

    /**
     * Also called Indirect Indexed.  Byte following the opcode contains the zero-page base
     * address.  The base address and the following byte, plus the Y register value, comprise
     * the effective address to store.  The only opcode that uses this type is STA.
     */
    INDIRECT_Y_STORE(new ExecutionFsm.IndirectYStoreFsm()),

    /**
     * Read-modify-write.
     */
    RMW_ZERO_PAGE(new ExecutionFsm.RmwZeroPageFsm()),
    RMW_ZERO_PAGE_X(new ExecutionFsm.RmwZeroPageXFsm()),
    RMW_ABSOLUTE(new ExecutionFsm.RmwAbsoluteFsm()),
    RMW_ABSOLUTE_X(new ExecutionFsm.RmwAbsoluteXFsm()),

    /**
     * Stack operations.  I'd rather use the term "pop" than "pull", but that's the way
     * it's documented.
     */
    PUSH(new ExecutionFsm.PushFsm()),
    PULL(new ExecutionFsm.PullFsm()),

    /**
     * Jump to subroutine.  It's the only opcode that uses this execution type.  It's always
     * an absolute two-byte address.  It pushes the PC to the stack then jumps to the
     * effective address.  RTS pops the address off the stack and loads it into the PC.
     */
    JSR(new ExecutionFsm.JumpSubFsm()),
    RTS(new ExecutionFsm.ReturnSubFsm()),

    /**
     * JMP is the only opcode that uses these execution types.  The indirect form uses the
     * opcode bytes as a base pointer, then jumps to the effective address it points to.
     */
    JMP_ABSOLUTE(new ExecutionFsm.JumpAbsoluteFsm()),
    JMP_INDIRECT(new ExecutionFsm.JumpIndirectFsm()),

    /**
     * Branch relative.  Adds the byte after the opcode to the PC if the operation's
     * criteria are met.  There is a one-cycle penalty if the branch is taken, and a
     * second penalty if it crosses a page boundary.
     */
    BRANCH(new ExecutionFsm.BranchFsm()),

    /**
     * BRK uses this execution type.  It is also used for processing other interrupts, but
     * won't have an associated opcode in the context.  It pushes the PC and the status
     * registers to the stack, then writes the appropriate vector to the PC.  Return from
     * interrupt essentially does the same in reverse order
     */
    INTERRUPT(new ExecutionFsm.InterruptFsm()),
    INTERRUPT_RETURN(new ExecutionFsm.InterruptReturnFsm())
    ;

    private final ExecutionFsm executionFsm;

    ExecutionType(ExecutionFsm executionFsm) {
        this.executionFsm = executionFsm;
    }

    public ExecutionFsm getFsm() {
        return executionFsm;
    }
}
