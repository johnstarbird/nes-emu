package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteYReadFsm extends ExecutionFsm {
    public AbsoluteYReadFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getY()),
                (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                (ctx) -> {
                    if (!ctx.pageCross) {
                        ctx.setData(ctx.memory.read(ctx.getEffectiveAddress()));
                        this.counter++;     // Skip the next cycle
                    }
                },
                (ctx) -> ctx.setData(ctx.memory.read(ctx.getEffectiveAddress())),
                this::opcodeActionAndFinish
        );
    }
}
