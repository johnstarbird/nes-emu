package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ZeroPageReadFsm extends ExecutionFsm {
    public ZeroPageReadFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setData(ctx.memory.read(ctx.getEffectiveAddress())),
                this::opcodeActionAndFinish
        );
    }
}
