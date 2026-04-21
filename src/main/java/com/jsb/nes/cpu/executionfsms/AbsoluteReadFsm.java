package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteReadFsm extends ExecutionFsm {
    public AbsoluteReadFsm() {
        this.steps = List.of(
                (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.effectiveAddressHigh = fsmUtil.pcNextByte(ctx),
                (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                this::opcodeActionAndFinish
        );
    }
}
