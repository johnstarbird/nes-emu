package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class IndirectXStoreFsm extends ExecutionFsm {
    public IndirectXStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.baseAddressLow = (fsmUtil.pcNextByte(ctx) + ctx.registers.getX().get()) & 0xFF,
                fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                (ctx) -> ctx.effectiveAddressLow = ctx.memory.read(ctx.baseAddressLow),
                (ctx) -> ctx.effectiveAddressHigh = ctx.memory.read((ctx.baseAddressLow + 1) & 0xFF),
                this::opcodeAction,     // Performs actual write
                this::finish
        );
    }
}
