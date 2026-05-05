package com.jsb.nes.cpu;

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
    SINGLE_BYTE(AddressMode.IMPLIED),

    /**
     * Technically, the same as the single byte instruction.  However, instead of
     * just affecting the internal state (e.g. a status flag), they perform an
     * action that writes to the accumulator which would otherwise write to memory.
     */
    ACCUMULATOR(AddressMode.ACCUMULATOR),

    /**
     * Immediate addressing instruction.  Data is in the byte following the opcode.
     */
    IMMEDIATE(AddressMode.IMMEDIATE),

    /**
     * Zero-page addressing read operation.  The byte following the opcode contains
     * the effective zero-page address of the data.  The X and Y variants use the
     * corresponding index register as an offset from the effective address.
     */
    ZERO_PAGE_READ(AddressMode.ZERO_PAGE),
    ZERO_PAGE_X_READ(AddressMode.ZERO_PAGE_X),
    ZERO_PAGE_Y_READ(AddressMode.ZERO_PAGE_Y),

    /**
     * Absolute addressing read operation.  The two bytes following the opcode contain
     * the effective address of the data, low byte then high.  The X and Y variants use
     * the corresponding index register as an offset from the effective address.
     */
    ABSOLUTE_READ(AddressMode.ABSOLUTE),
    ABSOLUTE_X_READ(AddressMode.ABSOLUTE_X),
    ABSOLUTE_Y_READ(AddressMode.ABSOLUTE_Y),

    /**
     * Also called Indexed Indirect.  Byte following the opcode contains the zero-page base
     * address.  This has the X register added to it (ignoring overflow).  The base address
     * and the following byte (again, ignoring overflow) comprise the effective address to read.
     */
    INDIRECT_X_READ(AddressMode.INDIRECT_X),

    /**
     * Also called Indirect Indexed.  Byte following the opcode contains the zero-page base
     * address.  The base address and the following byte, plus the Y register value, comprise
     * the effective address to read.
     */
    INDIRECT_Y_READ(AddressMode.INDIRECT_Y),

    /**
     * Zero-page addressing store operation.  The byte following the opcode contains
     * the effective zero-page address of the data.  The X and Y variants use the
     * corresponding index register as an offset from the effective address.
     */
    ZERO_PAGE_STORE(AddressMode.ZERO_PAGE),
    ZERO_PAGE_X_STORE(AddressMode.ZERO_PAGE_X),
    ZERO_PAGE_Y_STORE(AddressMode.ZERO_PAGE_Y),

    /**
     * Absolute addressing store operation.  The two bytes following the opcode contain
     * the effective address of the data, low byte then high.  The X and Y variants use
     * the corresponding index register as an offset from the effective address.
     */
    ABSOLUTE_STORE(AddressMode.ABSOLUTE),
    ABSOLUTE_X_STORE(AddressMode.ABSOLUTE_X),
    ABSOLUTE_Y_STORE(AddressMode.ABSOLUTE_Y),

    /**
     * Also called Indexed Indirect.  Byte following the opcode contains the zero-page base
     * address.  This has the X register added to it (ignoring overflow).  The base address
     * and the following byte (again, ignoring overflow) comprise the effective address to
     * store.  The only opcode that uses this type is STA.
     */
    INDIRECT_X_STORE(AddressMode.INDIRECT_X),

    /**
     * Also called Indirect Indexed.  Byte following the opcode contains the zero-page base
     * address.  The base address and the following byte, plus the Y register value, comprise
     * the effective address to store.  The only opcode that uses this type is STA.
     */
    INDIRECT_Y_STORE(AddressMode.INDIRECT_Y),

    /**
     * Read-modify-write.
     */
    RMW_ZERO_PAGE(AddressMode.ZERO_PAGE),
    RMW_ZERO_PAGE_X(AddressMode.ZERO_PAGE_X),
    RMW_ABSOLUTE(AddressMode.ABSOLUTE),
    RMW_ABSOLUTE_X(AddressMode.ABSOLUTE_X),

    /**
     * Stack operations.  I'd rather use the term "pop" than "pull", but that's the way
     * it's documented.
     */
    PUSH(AddressMode.IMPLIED),
    PULL(AddressMode.IMPLIED),

    /**
     * Jump to subroutine.  It's the only opcode that uses this execution type.  It's always
     * an absolute two-byte address.  It pushes the PC to the stack then jumps to the
     * effective address.  RTS pops the address off the stack and loads it into the PC.
     */
    JMP_SUBROUTINE(AddressMode.ABSOLUTE),
    RETURN_SUBROUTINE(AddressMode.IMPLIED),

    /**
     * JMP is the only opcode that uses these execution types.  The indirect form uses the
     * opcode bytes as a base pointer, then jumps to the effective address it points to.
     */
    JMP_ABSOLUTE(AddressMode.ABSOLUTE),
    JMP_INDIRECT(AddressMode.INDIRECT),

    /**
     * Branch relative.  Adds the byte after the opcode to the PC if the operation's
     * criteria are met.  There is a one-cycle penalty if the branch is taken, and a
     * second penalty if it crosses a page boundary.
     */
    BRANCH(AddressMode.RELATIVE),

    /**
     * BRK uses this execution type.  It is also used for processing other interrupts, but
     * won't have an associated opcode in the context.  It pushes the PC and the status
     * registers to the stack, then writes the appropriate vector to the PC.  Return from
     * interrupt essentially does the same in reverse order
     */
    INTERRUPT(AddressMode.IMPLIED),
    INTERRUPT_RETURN(AddressMode.IMPLIED)
    ;

    public final AddressMode addressMode;

    ExecutionType(AddressMode addressMode) {
        this.addressMode = addressMode;
    }
}
