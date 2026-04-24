package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ZeroPageXStoreFsm extends ExecutionFsm {
    public ZeroPageXStoreFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getX()),
                fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                this::opcodeAction,     // Performs actual write
                this::finish
        );
    }
}
