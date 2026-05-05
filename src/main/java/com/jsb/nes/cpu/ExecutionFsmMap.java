package com.jsb.nes.cpu;

import com.jsb.nes.cpu.executionfsms.*;
import jakarta.inject.Inject;

import java.util.EnumMap;

/**
 * Ideally, the FSMs should be initialized as a parameter of the ExecutionType enum,
 * which I tried to do at first.  Unfortunately, Enums are defined statically, which
 * means you can't inject dependencies into them.  I'd rather keep the FsmUtil class
 * as injectable for testing purposes, which means I need this kludge of a map instead.
 * Sorry.
 */
public class ExecutionFsmMap {

    private final EnumMap<ExecutionType, ExecutionFsm> fsmMap;

    @Inject
    public ExecutionFsmMap(
            AbsoluteReadFsm absoluteReadFsm, AbsoluteStoreFsm absoluteStoreFsm,
            AbsoluteXReadFsm absoluteXReadFsm, AbsoluteXStoreFsm absoluteXStoreFsm,
            AbsoluteYReadFsm absoluteYReadFsm, AbsoluteYStoreFsm absoluteYStoreFsm,
            AccumulatorFsm accumulatorFsm, BranchFsm branchFsm, ImmediateFsm immediateFsm,
            IndirectXReadFsm indirectXReadFsm, IndirectXStoreFsm indirectXStoreFsm,
            IndirectYReadFsm indirectYReadFsm, IndirectYStoreFsm indirectYStoreFsm,
            InterruptFsm interruptFsm, InterruptReturnFsm interruptReturnFsm,
            JumpAbsoluteFsm jumpAbsoluteFsm, JumpIndirectFsm jumpIndirectFsm,
            JumpSubFsm jumpSubFsm, ReturnSubFsm returnSubFsm,
            PushFsm pushFsm, PullFsm pullFsm,
            RmwAbsoluteFsm rmwAbsoluteFsm, RmwAbsoluteXFsm rmwAbsoluteXFsm,
            RmwZeroPageFsm rmwZeroPageFsm, RmwZeroPageXFsm rmwZeroPageXFsm,
            SingleByteFsm singleByteFsm,
            ZeroPageReadFsm zeroPageReadFsm, ZeroPageStoreFsm zeroPageStoreFsm,
            ZeroPageXReadFsm zeroPageXReadFsm, ZeroPageXStoreFsm zeroPageXStoreFsm,
            ZeroPageYReadFsm zeroPageYReadFsm, ZeroPageYStoreFsm zeroPageYStoreFsm) {

        fsmMap = new EnumMap<>(ExecutionType.class);
        fsmMap.put(ExecutionType.ABSOLUTE_READ, absoluteReadFsm);
        fsmMap.put(ExecutionType.ABSOLUTE_STORE, absoluteStoreFsm);
        fsmMap.put(ExecutionType.ABSOLUTE_X_READ, absoluteXReadFsm);
        fsmMap.put(ExecutionType.ABSOLUTE_X_STORE, absoluteXStoreFsm);
        fsmMap.put(ExecutionType.ABSOLUTE_Y_READ, absoluteYReadFsm);
        fsmMap.put(ExecutionType.ABSOLUTE_Y_STORE, absoluteYStoreFsm);
        fsmMap.put(ExecutionType.ACCUMULATOR, accumulatorFsm);
        fsmMap.put(ExecutionType.BRANCH, branchFsm);
        fsmMap.put(ExecutionType.IMMEDIATE, immediateFsm);
        fsmMap.put(ExecutionType.INDIRECT_X_READ, indirectXReadFsm);
        fsmMap.put(ExecutionType.INDIRECT_X_STORE, indirectXStoreFsm);
        fsmMap.put(ExecutionType.INDIRECT_Y_READ, indirectYReadFsm);
        fsmMap.put(ExecutionType.INDIRECT_Y_STORE, indirectYStoreFsm);
        fsmMap.put(ExecutionType.INTERRUPT, interruptFsm);
        fsmMap.put(ExecutionType.INTERRUPT_RETURN, interruptReturnFsm);
        fsmMap.put(ExecutionType.JMP_ABSOLUTE, jumpAbsoluteFsm);
        fsmMap.put(ExecutionType.JMP_INDIRECT, jumpIndirectFsm);
        fsmMap.put(ExecutionType.JMP_SUBROUTINE, jumpSubFsm);
        fsmMap.put(ExecutionType.RETURN_SUBROUTINE, returnSubFsm);
        fsmMap.put(ExecutionType.PUSH, pushFsm);
        fsmMap.put(ExecutionType.PULL, pullFsm);
        fsmMap.put(ExecutionType.RMW_ABSOLUTE, rmwAbsoluteFsm);
        fsmMap.put(ExecutionType.RMW_ABSOLUTE_X, rmwAbsoluteXFsm);
        fsmMap.put(ExecutionType.RMW_ZERO_PAGE, rmwZeroPageFsm);
        fsmMap.put(ExecutionType.RMW_ZERO_PAGE_X, rmwZeroPageXFsm);
        fsmMap.put(ExecutionType.SINGLE_BYTE, singleByteFsm);
        fsmMap.put(ExecutionType.ZERO_PAGE_READ, zeroPageReadFsm);
        fsmMap.put(ExecutionType.ZERO_PAGE_STORE, zeroPageStoreFsm);
        fsmMap.put(ExecutionType.ZERO_PAGE_X_READ, zeroPageXReadFsm);
        fsmMap.put(ExecutionType.ZERO_PAGE_X_STORE, zeroPageXStoreFsm);
        fsmMap.put(ExecutionType.ZERO_PAGE_Y_READ, zeroPageYReadFsm);
        fsmMap.put(ExecutionType.ZERO_PAGE_Y_STORE, zeroPageYStoreFsm);
    }

    public ExecutionFsm get(ExecutionType type) {
        return fsmMap.get(type);
    }
}
