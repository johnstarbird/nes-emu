package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteStoreFsm extends ExecutionFsm {
    public AbsoluteStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> {
                    opcodeAction(ctx);
                    ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte());
                },
                this::finish
        );
    }
}
