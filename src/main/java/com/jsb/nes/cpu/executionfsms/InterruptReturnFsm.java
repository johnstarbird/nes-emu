package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class InterruptReturnFsm extends ExecutionFsm {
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
