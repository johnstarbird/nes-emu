package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectYReadFsm extends ExecutionFsm {
    public IndirectYReadFsm() {
        this.steps = List.of(
                (ctx) -> ctx.indirectAddressLow = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.baseAddressLow = ctx.memory.read(ctx.getIndirectAddress()),
                (ctx) -> ctx.baseAddressHigh = ctx.memory.read((ctx.getIndirectAddress() + 1) & 0xFF),
                (ctx) -> {
                    fsmUtil.setEffectiveAddressLowIndexed(ctx, ctx.baseAddressLow, ctx.registers.getY());
                    fsmUtil.setEffectiveAddressHigh(ctx, ctx.baseAddressHigh);
                    if (!ctx.pageCross) {
                        ctx.data = ctx.memory.read(ctx.getEffectiveAddress());
                        this.counter++;     // Skip the next cycle
                    }
                },
                (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                this::opcodeActionAndFinish
        );
    }
}
