package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AbsoluteXStoreFsm extends ExecutionFsm {
    public AbsoluteXStoreFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getX()),
                (ctx) -> fsmUtil.setEffectiveAddressHigh(ctx, fsmUtil.pcNextByte(ctx)),
                (ctx) -> {},   // Reads and discards actual data
                (ctx) -> {
                    opcodeAction(ctx);
                    ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte());
                },
                this::finish
        );
    }
}
