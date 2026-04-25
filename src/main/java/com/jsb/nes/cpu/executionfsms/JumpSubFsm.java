package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class JumpSubFsm extends ExecutionFsm {
    public JumpSubFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> { },   // Stack pointer data, discarded
                (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.getPc().get() >> 8)),     // High byte
                (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.getPc().get() & 0xFF)),   // Low byte
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
