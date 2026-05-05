package com.jsb.nes.cpu;

import com.jsb.nes.cpu.executionfsms.AbsoluteReadFsm;
import com.jsb.nes.cpu.executionfsms.AbsoluteStoreFsm;
import com.jsb.nes.cpu.executionfsms.AbsoluteXReadFsm;
import com.jsb.nes.cpu.executionfsms.AbsoluteXStoreFsm;
import com.jsb.nes.cpu.executionfsms.AbsoluteYReadFsm;
import com.jsb.nes.cpu.executionfsms.AbsoluteYStoreFsm;
import com.jsb.nes.cpu.executionfsms.AccumulatorFsm;
import com.jsb.nes.cpu.executionfsms.BranchFsm;
import com.jsb.nes.cpu.executionfsms.ImmediateFsm;
import com.jsb.nes.cpu.executionfsms.IndirectXReadFsm;
import com.jsb.nes.cpu.executionfsms.IndirectXStoreFsm;
import com.jsb.nes.cpu.executionfsms.IndirectYReadFsm;
import com.jsb.nes.cpu.executionfsms.IndirectYStoreFsm;
import com.jsb.nes.cpu.executionfsms.InterruptFsm;
import com.jsb.nes.cpu.executionfsms.InterruptReturnFsm;
import com.jsb.nes.cpu.executionfsms.JumpAbsoluteFsm;
import com.jsb.nes.cpu.executionfsms.JumpIndirectFsm;
import com.jsb.nes.cpu.executionfsms.JumpSubFsm;
import com.jsb.nes.cpu.executionfsms.PullFsm;
import com.jsb.nes.cpu.executionfsms.PushFsm;
import com.jsb.nes.cpu.executionfsms.ReturnSubFsm;
import com.jsb.nes.cpu.executionfsms.RmwAbsoluteFsm;
import com.jsb.nes.cpu.executionfsms.RmwAbsoluteXFsm;
import com.jsb.nes.cpu.executionfsms.RmwZeroPageFsm;
import com.jsb.nes.cpu.executionfsms.RmwZeroPageXFsm;
import com.jsb.nes.cpu.executionfsms.SingleByteFsm;
import com.jsb.nes.cpu.executionfsms.ZeroPageReadFsm;
import com.jsb.nes.cpu.executionfsms.ZeroPageStoreFsm;
import com.jsb.nes.cpu.executionfsms.ZeroPageXReadFsm;
import com.jsb.nes.cpu.executionfsms.ZeroPageXStoreFsm;
import com.jsb.nes.cpu.executionfsms.ZeroPageYReadFsm;
import com.jsb.nes.cpu.executionfsms.ZeroPageYStoreFsm;

/**
 * Type of instruction being executed.  This will indicate what states will be
 * executed for a given instruction (or interrupt).  The address mode for each
 * type is specified for instruction logging purposes.
 */
public enum ExecutionType {
    /**
     * Single byte instruction (other than BRK, RTS, and RTI).  They only affect
     * the internal state of the CPU
     */
    SINGLE_BYTE(AddressMode.IMPLIED, new SingleByteFsm()),

    /**
     * Technically, the same as the single byte instruction.  However, instead of
     * just affecting the internal state (e.g. a status flag), they perform an
     * action that writes to the accumulator which would otherwise write to memory.
     */
    ACCUMULATOR(AddressMode.ACCUMULATOR, new AccumulatorFsm()),

    /**
     * Immediate addressing instruction.  Data is in the byte following the opcode.
     */
    IMMEDIATE(AddressMode.IMMEDIATE, new ImmediateFsm()),

    /**
     * Zero-page addressing read operation.  The byte following the opcode contains
     * the effective zero-page address of the data.  The X and Y variants use the
     * corresponding index register as an offset from the effective address.
     */
    ZERO_PAGE_READ(AddressMode.ZERO_PAGE, new ZeroPageReadFsm()),
    ZERO_PAGE_X_READ(AddressMode.ZERO_PAGE_X, new ZeroPageXReadFsm()),
    ZERO_PAGE_Y_READ(AddressMode.ZERO_PAGE_Y, new ZeroPageYReadFsm()),

    /**
     * Absolute addressing read operation.  The two bytes following the opcode contain
     * the effective address of the data, low byte then high.  The X and Y variants use
     * the corresponding index register as an offset from the effective address.
     */
    ABSOLUTE_READ(AddressMode.ABSOLUTE, new AbsoluteReadFsm()),
    ABSOLUTE_X_READ(AddressMode.ABSOLUTE_X, new AbsoluteXReadFsm()),
    ABSOLUTE_Y_READ(AddressMode.ABSOLUTE_Y, new AbsoluteYReadFsm()),

    /**
     * Also called Indexed Indirect.  Byte following the opcode contains the zero-page base
     * address.  This has the X register added to it (ignoring overflow).  The base address
     * and the following byte (again, ignoring overflow) comprise the effective address to read.
     */
    INDIRECT_X_READ(AddressMode.INDIRECT_X, new IndirectXReadFsm()),

    /**
     * Also called Indirect Indexed.  Byte following the opcode contains the zero-page base
     * address.  The base address and the following byte, plus the Y register value, comprise
     * the effective address to read.
     */
    INDIRECT_Y_READ(AddressMode.INDIRECT_Y, new IndirectYReadFsm()),

    /**
     * Zero-page addressing store operation.  The byte following the opcode contains
     * the effective zero-page address of the data.  The X and Y variants use the
     * corresponding index register as an offset from the effective address.
     */
    ZERO_PAGE_STORE(AddressMode.ZERO_PAGE, new ZeroPageStoreFsm()),
    ZERO_PAGE_X_STORE(AddressMode.ZERO_PAGE_X, new ZeroPageXStoreFsm()),
    ZERO_PAGE_Y_STORE(AddressMode.ZERO_PAGE_Y, new ZeroPageYStoreFsm()),

    /**
     * Absolute addressing store operation.  The two bytes following the opcode contain
     * the effective address of the data, low byte then high.  The X and Y variants use
     * the corresponding index register as an offset from the effective address.
     */
    ABSOLUTE_STORE(AddressMode.ABSOLUTE, new AbsoluteStoreFsm()),
    ABSOLUTE_X_STORE(AddressMode.ABSOLUTE_X, new AbsoluteXStoreFsm()),
    ABSOLUTE_Y_STORE(AddressMode.ABSOLUTE_Y, new AbsoluteYStoreFsm()),

    /**
     * Also called Indexed Indirect.  Byte following the opcode contains the zero-page base
     * address.  This has the X register added to it (ignoring overflow).  The base address
     * and the following byte (again, ignoring overflow) comprise the effective address to
     * store.  The only opcode that uses this type is STA.
     */
    INDIRECT_X_STORE(AddressMode.INDIRECT_X, new IndirectXStoreFsm()),

    /**
     * Also called Indirect Indexed.  Byte following the opcode contains the zero-page base
     * address.  The base address and the following byte, plus the Y register value, comprise
     * the effective address to store.  The only opcode that uses this type is STA.
     */
    INDIRECT_Y_STORE(AddressMode.INDIRECT_Y, new IndirectYStoreFsm()),

    /**
     * Read-modify-write.
     */
    RMW_ZERO_PAGE(AddressMode.ZERO_PAGE, new RmwZeroPageFsm()),
    RMW_ZERO_PAGE_X(AddressMode.ZERO_PAGE_X, new RmwZeroPageXFsm()),
    RMW_ABSOLUTE(AddressMode.ABSOLUTE, new RmwAbsoluteFsm()),
    RMW_ABSOLUTE_X(AddressMode.ABSOLUTE_X, new RmwAbsoluteXFsm()),

    /**
     * Stack operations.  I'd rather use the term "pop" than "pull", but that's the way
     * it's documented.
     */
    PUSH(AddressMode.IMPLIED, new PushFsm()),
    PULL(AddressMode.IMPLIED, new PullFsm()),

    /**
     * Jump to subroutine.  It's the only opcode that uses this execution type.  It's always
     * an absolute two-byte address.  It pushes the PC to the stack then jumps to the
     * effective address.  RTS pops the address off the stack and loads it into the PC.
     */
    JMP_SUBROUTINE(AddressMode.ABSOLUTE, new JumpSubFsm()),
    RETURN_SUBROUTINE(AddressMode.IMPLIED, new ReturnSubFsm()),

    /**
     * JMP is the only opcode that uses these execution types.  The indirect form uses the
     * opcode bytes as a base pointer, then jumps to the effective address it points to.
     */
    JMP_ABSOLUTE(AddressMode.ABSOLUTE, new JumpAbsoluteFsm()),
    JMP_INDIRECT(AddressMode.INDIRECT, new JumpIndirectFsm()),

    /**
     * Branch relative.  Adds the byte after the opcode to the PC if the operation's
     * criteria are met.  There is a one-cycle penalty if the branch is taken, and a
     * second penalty if it crosses a page boundary.
     */
    BRANCH(AddressMode.RELATIVE, new BranchFsm()),

    /**
     * BRK uses this execution type.  It is also used for processing other interrupts, but
     * won't have an associated opcode in the context.  It pushes the PC and the status
     * registers to the stack, then writes the appropriate vector to the PC.  Return from
     * interrupt essentially does the same in reverse order
     */
    INTERRUPT(AddressMode.IMPLIED, new InterruptFsm()),
    INTERRUPT_RETURN(AddressMode.IMPLIED, new InterruptReturnFsm())
    ;

    private final ExecutionFsm executionFsm;
    public final AddressMode addressMode;

    ExecutionType(AddressMode addressMode, ExecutionFsm executionFsm) {
        this.addressMode = addressMode;
        this.executionFsm = executionFsm;
    }

    public ExecutionFsm getFsm() {
        return executionFsm;
    }
}
