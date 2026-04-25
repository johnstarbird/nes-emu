package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectXReadFsm extends ExecutionFsm {
    public IndirectXReadFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setBaseAddressLow((fsmUtil.pcNextByte(ctx) + ctx.registers.getX().get()) & 0xFF),
                (ctx) -> { },   // Read zero-page address without indexing, then drop the data
                (ctx) -> ctx.setEffectiveAddressLow(ctx.memory.read(ctx.getBaseAddressLow())),
                (ctx) -> ctx.setEffectiveAddressHigh(ctx.memory.read((ctx.getBaseAddressLow() + 1) & 0xFF)),
                (ctx) -> ctx.setData(ctx.memory.read(ctx.getEffectiveAddress())),
                this::opcodeActionAndFinish
        );
    }
}
