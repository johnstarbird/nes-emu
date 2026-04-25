package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class RmwAbsoluteXFsm extends ExecutionFsm {
    public RmwAbsoluteXFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getX()),
                (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                (ctx) -> { },   // Data discarded
                (ctx) -> ctx.setData(ctx.memory.read(ctx.getEffectiveAddress())),
                this::opcodeAction,
                (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte()),
                this::finish
        );
    }
}
