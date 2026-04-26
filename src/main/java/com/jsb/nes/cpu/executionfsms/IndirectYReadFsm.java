package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectYReadFsm extends ExecutionFsm {
    public IndirectYReadFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setIndirectAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setBaseAddressLow(ctx.memory.read(ctx.getIndirectAddress())),
                (ctx) -> ctx.setBaseAddressHigh(ctx.memory.read((ctx.getIndirectAddress() + 1) & 0xFF)),
                (ctx) -> {
                    fsmUtil.setEffectiveAddressLowIndexed(ctx, ctx.getBaseAddressLow(), ctx.registers.getY());
                    fsmUtil.setEffectiveAddressHigh(ctx, ctx.getBaseAddressHigh());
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
