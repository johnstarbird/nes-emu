package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteStoreFsm extends ExecutionFsm {
    public AbsoluteStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                (ctx) -> {
                    opcodeAction(ctx);
                    ctx.memory.write(ctx.getEffectiveAddress(), (byte) ctx.data);
                },
                this::finish
        );
    }
}
