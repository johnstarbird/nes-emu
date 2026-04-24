package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class RmwZeroPageXFsm extends ExecutionFsm {
    public RmwZeroPageXFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getX()),
                fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                this::opcodeAction,
                (ctx) -> ctx.memory.write(ctx.getEffectiveAddress(), (byte) ctx.data),
                this::finish
        );
    }
}
