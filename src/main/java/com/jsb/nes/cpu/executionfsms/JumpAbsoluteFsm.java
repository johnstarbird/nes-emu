package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class JumpAbsoluteFsm extends ExecutionFsm {
    public JumpAbsoluteFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
