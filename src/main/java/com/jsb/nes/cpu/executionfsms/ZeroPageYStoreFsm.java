package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ZeroPageYStoreFsm extends ExecutionFsm {
    public ZeroPageYStoreFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getY()),
                (ctx) -> { },   // Read zero-page address without indexing, then drop the data
                (ctx) -> {
                    opcodeAction(ctx);
                    ctx.memory.write(ctx.getEffectiveAddress(), ctx.getDataAsByte());
                },
                this::finish
        );
    }
}
