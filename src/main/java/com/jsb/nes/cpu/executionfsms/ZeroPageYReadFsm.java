package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ZeroPageYReadFsm extends ExecutionFsm {
    public ZeroPageYReadFsm() {
        this.steps = List.of(
                (ctx) -> fsmUtil.setEffectiveAddressLowIndexed(ctx, fsmUtil.pcNextByte(ctx), ctx.registers.getY()),
                fsmUtil::nop,   // Read zero-page address without indexing, then drop the data
                (ctx) -> ctx.data = ctx.memory.read(ctx.getEffectiveAddress()),
                this::opcodeActionAndFinish
        );
    }
}
