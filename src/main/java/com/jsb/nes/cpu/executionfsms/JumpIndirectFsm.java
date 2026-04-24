package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class JumpIndirectFsm extends ExecutionFsm {
    public JumpIndirectFsm() {
        this.steps = List.of(
                (ctx) -> ctx.baseAddressLow = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.baseAddressHigh = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.effectiveAddressLow = ctx.memory.read(ctx.getBaseAddress()),
                (ctx) -> ctx.effectiveAddressHigh = ctx.memory.read(ctx.getBaseAddress() + 1),
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
