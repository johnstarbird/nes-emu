package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ReturnSubFsm extends ExecutionFsm {
    public ReturnSubFsm() {
        this.steps = List.of(
                (ctx) -> { },   // Next PC byte, discarded
                (ctx) -> { },   // Stack pointer data, discarded
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pullFromStack(ctx)),
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pullFromStack(ctx)),
                (ctx) -> { },   // Stack pointer data, discarded
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress() + 1);
                    finish(ctx);
                }
        );
    }
}
