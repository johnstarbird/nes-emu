package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteYStoreFsm extends ExecutionFsm {
    public AbsoluteYStoreFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.y),
                (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                fsmUtil::nop,   // Discards actual data
                this::opcodeAction,     // Performs actual write
                this::finish
        );
    }
}
