package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class BranchFsm extends ExecutionFsm {
    public BranchFsm() {
        this.steps = List.of(
                (ctx) -> {
                    ctx.branchOffset = (byte) fsmUtil.pcNextByte(ctx);
                    int pc = ctx.registers.getPc().get();
                    int effectiveAddress = pc + ctx.branchOffset;
                    ctx.setEffectiveAddress(effectiveAddress);
                    ctx.pageCross = byteUtil.highByte(effectiveAddress) != byteUtil.highByte(pc);
                },
                (ctx) -> {
                    opcodeAction(ctx);      // Put result in context.branchTaken boolean
                    if (!ctx.branchTaken) {
                        finish(ctx);
                    }
                },
                (ctx) -> {
                    if (!ctx.pageCross) {
                        ctx.registers.getPc().set(ctx.getEffectiveAddress());
                        finish(ctx);
                    }
                },
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
