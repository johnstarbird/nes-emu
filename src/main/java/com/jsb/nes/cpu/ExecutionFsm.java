package com.jsb.nes.cpu;

import jakarta.inject.Inject;

import java.util.List;
import java.util.function.Consumer;

public abstract class ExecutionFsm {

    @Inject
    protected FsmUtil fsmUtil;

    protected List<Consumer<ExecutionContext>> steps;
    protected int counter = 0;

    /**
     * Execute the next step of the FSM
     * @param context Execution context
     */
    public void step(ExecutionContext context) {
        steps.get(counter++).accept(context);
    }

    /**
     * Perform the opcode's logic
     * @param context Execution context
     */
    void opcodeAction(ExecutionContext context) {
        context.action.accept(context);
    }

    /**
     * Finish up the FSM and prepare for the next round.  Don't think of this as part
     * of the instruction processing, just housekeeping for the state machine.
     * @param context Execution context
     */
    protected void finish(ExecutionContext context) {
        this.counter = 0;
        context.executionDone = true;
    }

    /**
     * Convenience function to do opcode action and finish immediately.
     * @param context Execution context
     */
    protected void opcodeActionAndFinish(ExecutionContext context) {
        opcodeAction(context);
        finish(context);
    }


    /*
     * =========================
     * FSMs for opcode execution
     * =========================
     *
     * Let's get technical for a moment, because we kind of smoosh some of the operations
     * together.  The cycle called T0 is where the opcode of the current instruction is
     * decoded.  For some instructions, the logic of the PREVIOUS instruction runs at the
     * same time.  Some documents show T0 as the first cycle, some move it to the end,
     * and some have it in both places.  Don't get thrown by the inconsistency.
     *
     * In this implementation, we start the state machine on the instruction after T0.
     * The final step runs the operation logic, but doesn't decode the next instruction.
     * On the next cycle, we'll read the opcode and decode it before we start the state
     * machine for the new instruction, so we're effectively doing that part of T0 between
     * cycles. We also check for pending interrupts at that time, in case we need to run
     * the ISR first.
     */

    public static class SingleByteFsm extends ExecutionFsm {
        public SingleByteFsm() {
            this.steps = List.of(
                    this::opcodeAction,
                    this::finish
            );
        }
    }

    public static class ImmediateFsm extends ExecutionFsm {
        public ImmediateFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.data = fsmUtil.pcNextByte(ctx),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class ZeroPageReadFsm extends ExecutionFsm {
        public ZeroPageReadFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class ZeroPageXReadFsm extends ExecutionFsm {
        public ZeroPageXReadFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.x),
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class ZeroPageYReadFsm extends ExecutionFsm {
        public ZeroPageYReadFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.y),
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class AbsoluteReadFsm extends ExecutionFsm {
        public AbsoluteReadFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class AbsoluteXReadFsm extends ExecutionFsm {
        public AbsoluteXReadFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.x),
                    (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                    (ctx) -> {
                        if (!ctx.pageCross) {
                            ctx.data = ctx.memory.read(ctx.getEffectiveAddress());
                            this.counter++;     // Skip the next cycle
                        }
                    },
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class AbsoluteYReadFsm extends ExecutionFsm {
        public AbsoluteYReadFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.y),
                    (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                    (ctx) -> {
                        if (!ctx.pageCross) {
                            ctx.data = ctx.memory.read(ctx.getEffectiveAddress());
                            this.counter++;     // Skip the next cycle
                        }
                    },
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }


    public static class IndirectXReadFsm extends ExecutionFsm {
        public IndirectXReadFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.baseAddressLow = (fsmUtil.pcNextByte(ctx) + ctx.registers.x.get()) & 0xFF,
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    (ctx) -> ctx.effectiveAddressLow = ctx.memory.read(ctx.baseAddressLow),
                    (ctx) -> ctx.effectiveAddressHigh = ctx.memory.read((ctx.baseAddressLow + 1) & 0xFF),
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class IndirectYReadFsm extends ExecutionFsm {
        public IndirectYReadFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.indirectAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.baseAddressLow = ctx.memory.read(ctx.getIndirectAddress()),
                    (ctx) -> ctx.baseAddressHigh = ctx.memory.read((ctx.getIndirectAddress() + 1) & 0xFF),
                    (ctx) -> {
                        fsmUtil.setEffectiveAddressLowIndexed(ctx, ctx.baseAddressLow, ctx.registers.y);
                        fsmUtil.setEffectiveAddressHigh(ctx, ctx.baseAddressHigh);
                        if (!ctx.pageCross) {
                            ctx.data = ctx.memory.read(ctx.getEffectiveAddress());
                            this.counter++;     // Skip the next cycle
                        }
                    },
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class ZeroPageStoreFsm extends ExecutionFsm {
        public ZeroPageStoreFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class ZeroPageXStoreFsm extends ExecutionFsm {
        public ZeroPageXStoreFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.x),
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class ZeroPageYStoreFsm extends ExecutionFsm {
        public ZeroPageYStoreFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.y),
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class AbsoluteStoreFsm extends ExecutionFsm {
        public AbsoluteStoreFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class AbsoluteXStoreFsm extends ExecutionFsm {
        public AbsoluteXStoreFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.x),
                    (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                    fsmUtil::nop,   // Discards actual data
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class AbsoluteYStoreFsm extends ExecutionFsm {
        public AbsoluteYStoreFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.y),
                    (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                    fsmUtil::nop,   // Discards actual data
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }


    public static class IndirectXStoreFsm extends ExecutionFsm {
        public IndirectXStoreFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.baseAddressLow = (fsmUtil.pcNextByte(ctx) + ctx.registers.x.get()) & 0xFF,
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    (ctx) -> ctx.effectiveAddressLow = ctx.memory.read(ctx.baseAddressLow),
                    (ctx) -> ctx.effectiveAddressHigh = ctx.memory.read((ctx.baseAddressLow + 1) & 0xFF),
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class IndirectYStoreFsm extends ExecutionFsm {
        public IndirectYStoreFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.indirectAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.baseAddressLow = ctx.memory.read(ctx.getIndirectAddress()),
                    (ctx) -> ctx.baseAddressHigh = ctx.memory.read((ctx.getIndirectAddress() + 1) & 0xFF),
                    (ctx) -> {
                        fsmUtil.setEffectiveAddressLowIndexed(ctx, ctx.baseAddressLow, ctx.registers.y);
                        fsmUtil.setEffectiveAddressHigh(ctx, ctx.baseAddressHigh);
                    },
                    this::opcodeAction,     // Performs actual write
                    this::finish
            );
        }
    }

    public static class RmwZeroPageFsm extends ExecutionFsm {
        public RmwZeroPageFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeAction,
                    (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), (byte) ctx.data),
                    this::finish

            );
        }
    }

    public static class RmwZeroPageXFsm extends ExecutionFsm {
        public RmwZeroPageXFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.x),
                    fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeAction,
                    (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), (byte) ctx.data),
                    this::finish
            );
        }
    }

    public static class RmwAbsoluteFsm extends ExecutionFsm {
        public RmwAbsoluteFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeAction,
                    (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), (byte) ctx.data),
                    this::finish
            );
        }
    }

    public static class RmwAbsoluteXFsm extends ExecutionFsm {
        public RmwAbsoluteXFsm() {
            this.steps = List.of(
                    (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.x),
                    (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                    fsmUtil::nop,   // Data discarded
                    (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                    this::opcodeAction,
                    (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), (byte) ctx.data),
                    this::finish
            );
        }
    }

    // Reminder:  when pushing the flags register, be sure to push the B-flag as 1.
    public static class PushFsm extends ExecutionFsm {
        public PushFsm() {
            this.steps = List.of(
                    this::opcodeAction,
                    (ctx) -> fsmUtil.pushToStack(ctx, ctx.data),
                    this::finish
            );
        }
    }

    public static class PullFsm extends ExecutionFsm {
        public PullFsm() {
            this.steps = List.of(
                    fsmUtil::nop,   // Next opcode, discarded
                    fsmUtil::nop,   // Data at SP, discarded
                    (ctx) -> ctx.data = fsmUtil.pullFromStack(ctx),
                    this::opcodeActionAndFinish
            );
        }
    }

    public static class JumpSubFsm extends ExecutionFsm {
        public JumpSubFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    fsmUtil::nop,   // Stack pointer data, discarded
                    (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.pc.get() >> 8)),     // High byte
                    (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.pc.get() & 0xFF)),   // Low byte
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.getEffectiveAddress());
                        finish(ctx);
                    }
            );
        }
    }

    public static class ReturnSubFsm extends ExecutionFsm {
        public ReturnSubFsm() {
            this.steps = List.of(
                    fsmUtil::nop,   // Next PC byte, discarded
                    fsmUtil::nop,   // Stack pointer data, discarded
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pullFromStack(ctx),
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pullFromStack(ctx),
                    fsmUtil::nop,   // Stack pointer data, discarded
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.getEffectiveAddress());
                        finish(ctx);
                    }
            );
        }
    }

    public static class JumpAbsoluteFsm extends ExecutionFsm {
        public JumpAbsoluteFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.getEffectiveAddress());
                        finish(ctx);
                    }
            );
        }
    }

    public static class JumpIndirectFsm extends ExecutionFsm {
        public JumpIndirectFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.baseAddressLow = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.baseAddressHigh = fsmUtil.pcNextByte(ctx),
                    (ctx) -> ctx.effectiveAddressLow = ctx.memory.read(ctx.getBaseAddress()),
                    (ctx) -> ctx.effectiveAddressHigh = ctx.memory.read(ctx.getBaseAddress() + 1),
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.getEffectiveAddress());
                        finish(ctx);
                    }
            );
        }
    }

    public static class BranchFsm extends ExecutionFsm {
        public BranchFsm() {
            this.steps = List.of(
                    (ctx) -> ctx.branchOffset = (byte) fsmUtil.pcNextByte(ctx),
                    (ctx) -> {
                        opcodeAction(ctx);      // Put result in context.branchTaken boolean
                        if (!ctx.branchTaken) {
                            finish(ctx);
                        }
                    },
                    (ctx) -> {
                        int pc = ctx.registers.pc.get();
                        int newPc = pc + ctx.branchOffset;
                        ctx.pageCross = (newPc >> 8) != (pc >> 8);
                        if (!ctx.pageCross) {
                            ctx.registers.pc.set(newPc);
                            finish(ctx);
                        }
                    },
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.registers.pc.get() + ctx.branchOffset);
                        finish(ctx);
                    }
            );
        }
    }

    public static class InterruptFsm extends ExecutionFsm {
        public InterruptFsm() {
            this.steps = List.of(
                    (ctx) -> {
                        // If we're executing a BRK, we want to save the PC as pointing to the following
                        // instruction so that it doesn't execute BRK again when it returns.  For all other
                        // interrupts, the PC is pointing to the interrupted instruction, so keep it there.
                        if (ctx.currentInterrupt == Interrupt.BRK) {
                            ctx.registers.pc.increment();
                        }
                    },
                    (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.pc.get() >> 8)),     // High byte
                    (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.pc.get() & 0xFF)),   // Low byte
                    (ctx) -> {
                        // The B flag isn't actually a bit in the status register, but an internal signal
                        // in the CPU.  By pushing it with the status register, it can be used to distinguish
                        // between a BRK and an IRQ, since they both use the same interrupt vector.
                        int status = ctx.registers.status.get();
                        if (ctx.currentInterrupt == Interrupt.BRK) {
                            status |= StatusRegister.FLAG_B;
                        } else {
                            status &= ~StatusRegister.FLAG_B;
                        }
                        fsmUtil.pushToStack(ctx, status);
                    },
                    (ctx) -> ctx.effectiveAddressLow = ctx.memory.read(ctx.currentInterrupt.getVector()),
                    (ctx) -> ctx.effectiveAddressHigh = ctx.memory.read(ctx.currentInterrupt.getVector() + 1),
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.getEffectiveAddress());
                        finish(ctx);
                    }
            );
        }
    }

    public static class InterruptReturnFsm extends ExecutionFsm {
        public InterruptReturnFsm() {
            this.steps = List.of(
                    fsmUtil::nop,   // Read next PC value, then drop it
                    fsmUtil::nop,   // Read SP, then drop it
                    (ctx) -> ctx.registers.status.set(fsmUtil.pullFromStack(ctx)),
                    (ctx) -> ctx.effectiveAddressLow = fsmUtil.pullFromStack(ctx),
                    (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pullFromStack(ctx),
                    (ctx) -> {
                        ctx.registers.pc.set(ctx.effectiveAddressHigh << 8 | ctx.effectiveAddressLow);
                        finish(ctx);
                    }
            );
        }
    }
}
