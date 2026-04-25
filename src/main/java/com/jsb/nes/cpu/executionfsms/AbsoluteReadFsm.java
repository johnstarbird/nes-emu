package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteReadFsm extends ExecutionFsm {
    public AbsoluteReadFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setData(ctx.memory.read(ctx.getEffectiveAddress())),
                this::opcodeActionAndFinish
        );
    }
}
