package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectYStoreFsm extends ExecutionFsm {
    public IndirectYStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.indirectAddressLow = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.baseAddressLow = ctx.memory.read(ctx.getIndirectAddress()),
                (ctx) -> ctx.baseAddressHigh = ctx.memory.read((ctx.getIndirectAddress() + 1) & 0xFF),
                (ctx) -> {
                    fsmUtil.setEffectiveAddressLowIndexed(ctx, ctx.baseAddressLow, ctx.registers.getY());
                    fsmUtil.setEffectiveAddressHigh(ctx, ctx.baseAddressHigh);
                },
                this::opcodeAction,     // Performs actual write
                this::finish
        );
    }
}
