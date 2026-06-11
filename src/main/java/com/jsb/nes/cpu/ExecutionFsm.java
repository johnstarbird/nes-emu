package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.cpu.executionfsms.FsmUtil;
import jakarta.inject.Inject;

import java.util.List;
import java.util.function.Consumer;

/**
 * Base class for the instruction cycle FSMs.  I know it's a bit generous to call them
 * state machines, when they're mostly just linear steps of a sequence, but that's my
 * choice, and I'm sticking to it.
 * <br>
 * One technical point about the FSMs is how they segue from one to the next.  Some of
 * the instructions have cycles that kind of smoosh together.  The cycle that most
 * documentation refers to as T0 is where the opcode of the currently running instruction
 * is decoded.  For some instructions, the logic of the PREVIOUS instruction runs during
 * the same cycle.  Some documents show T0 as the first cycle, some move it to the end,
 * and some have it in both places.  Don't get thrown by the inconsistency.
 * <br>
 * In this implementation, we start the state machine on the cycle after T0.  The final
 * step finishes the operation logic, but doesn't decode the next instruction.
 * On the next cycle, we'll read the opcode and decode it before we start the state
 * machine for the new instruction, so we're effectively doing that part of T0 between
 * cycles. We also check for pending interrupts at that time, in case we need to run
 * the ISR first.
 */
public abstract class ExecutionFsm {

    @Inject
    protected FsmUtil fsmUtil;

    @Inject
    protected ByteUtil byteUtil;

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
    protected void opcodeAction(ExecutionContext context) {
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
     * Reset the FSM from external source.  Typically because we're resetting the system.
     * @param context Execution context
     */
    public void abort(ExecutionContext context) {
        finish(context);
    }

    /**
     * Convenience function to do opcode action and finish immediately.
     * @param context Execution context
     */
    protected void opcodeActionAndFinish(ExecutionContext context) {
        opcodeAction(context);
        finish(context);
    }
}
