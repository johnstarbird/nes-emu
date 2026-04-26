package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class JumpIndirectFsm extends ExecutionFsm {
    public JumpIndirectFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setBaseAddressLow(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setBaseAddressHigh(fsmUtil.pcNextByte(ctx)),
                (ctx) -> ctx.setEffectiveAddressLow(ctx.memory.read(ctx.getBaseAddress())),
                (ctx) -> {
                    int baseAddress = ctx.getBaseAddress();
                    // Bug in the hardware:  If the low byte of the indirect address is 0xFF,
                    // the CPU doesn't increment the high byte properly
                    if ((baseAddress & 0xFF) == 0xFF) {
                        baseAddress &= ~0xFF;
                    } else {
                        baseAddress++;
                    }
                    ctx.setEffectiveAddressHigh(ctx.memory.read(baseAddress));
                },
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
