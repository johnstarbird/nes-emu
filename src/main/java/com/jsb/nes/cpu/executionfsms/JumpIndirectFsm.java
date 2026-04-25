package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class JumpIndirectFsm extends ExecutionFsm {
    public JumpIndirectFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setBaseAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setBaseAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setEffectiveAddressLow(ctx.memory.read(ctx.getBaseAddress())),
                (ctx) -> ctx.setEffectiveAddressHigh(ctx.memory.read(ctx.getBaseAddress() + 1)),
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
