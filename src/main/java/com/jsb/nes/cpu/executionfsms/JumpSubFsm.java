package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class JumpSubFsm extends ExecutionFsm {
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
