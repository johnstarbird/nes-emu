package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectYStoreFsm extends ExecutionFsm {
    public IndirectYStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setIndirectAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setBaseAddressLow(ctx.memory.read(ctx.getIndirectAddress())),
                (ctx) -> ctx.setBaseAddressHigh(ctx.memory.read((ctx.getIndirectAddress() + 1) & 0xFF)),
                (ctx) -> {
                    fsmUtil.setEffectiveAddressLowIndexed(ctx, ctx.getBaseAddressLow(), ctx.registers.getY());
                    fsmUtil.setEffectiveAddressHigh(ctx, ctx.getBaseAddressHigh());
                },
                (ctx) -> {
                    opcodeAction(ctx);
                    ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte());
                },
                this::finish
        );
    }
}
