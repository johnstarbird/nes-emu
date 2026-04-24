package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ReturnSubFsm extends ExecutionFsm {
    public ReturnSubFsm() {
        this.steps = List.of(
                fsmUtil::nop,   // Next PC byte, discarded
                fsmUtil::nop,   // Stack pointer data, discarded
                (ctx) -> ctx.effectiveAddressLow = fsmUtil.pullFromStack(ctx),
                (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pullFromStack(ctx),
                fsmUtil::nop,   // Stack pointer data, discarded
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
