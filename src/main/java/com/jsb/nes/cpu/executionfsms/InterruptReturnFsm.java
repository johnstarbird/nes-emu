package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

import static com.jsb.nes.cpu.register.StatusRegister.FLAG_1;
import static com.jsb.nes.cpu.register.StatusRegister.FLAG_B;

public class InterruptReturnFsm extends ExecutionFsm {
    public InterruptReturnFsm() {
        this.steps = List.of(
                (ctx) -> { },   // Read next PC value, then drop it
                (ctx) -> { },   // Read SP, then drop it
                (ctx) -> ctx.registers.getStatus().set(fsmUtil.pullFromStack(ctx) & ~(FLAG_B | FLAG_1)),
                (ctx) -> ctx.setEffectiveAddressLow(fsmUtil.pullFromStack(ctx)),
                (ctx) -> ctx.setEffectiveAddressHigh(fsmUtil.pullFromStack(ctx)),
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddressHigh() << 8 | ctx.getEffectiveAddressLow());
                    finish(ctx);
                }
        );
    }
}
