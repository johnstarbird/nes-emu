package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectXStoreFsm extends ExecutionFsm {
    public IndirectXStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setBaseAddressLow((fsmUtil.pcNextByte(ctx) + ctx.registers.getX().get()) & 0xFF),
                (ctx) -> { },   // Read zero-page address without indexing, then drop the data
                (ctx) -> ctx.setEffectiveAddressLow(ctx.memory.read(ctx.getBaseAddressLow())),
                (ctx) -> ctx.setEffectiveAddressHigh(ctx.memory.read((ctx.getBaseAddressLow() + 1) & 0xFF)),
                (ctx) -> {
                    opcodeAction(ctx);
                    ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte());
                },
                this::finish
        );
    }
}
