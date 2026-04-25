package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class RmwAbsoluteFsm extends ExecutionFsm {
    public RmwAbsoluteFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setData(ctx.memory.read(ctx.getEffectiveAddress())),
                this::opcodeAction,
                (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte()),
                this::finish
        );
    }
}
