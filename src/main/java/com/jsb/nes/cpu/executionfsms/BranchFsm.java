package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class BranchFsm extends ExecutionFsm {
    public BranchFsm() {
        this.steps = List.of(
                (ctx) -> ctx.branchOffset = (byte) fsmUtil.pcNextByte(ctx),
                (ctx) -> {
                    opcodeAction(ctx);      // Put result in context.branchTaken boolean
                    if (!ctx.branchTaken) {
                        finish(ctx);
                    }
                },
                (ctx) -> {
                    int pc = ctx.registers.pc.get();
                    int newPc = pc + ctx.branchOffset;
                    ctx.pageCross = (newPc >> 8) != (pc >> 8);
                    if (!ctx.pageCross) {
                        ctx.registers.pc.set(newPc);
                        finish(ctx);
                    }
                },
                (ctx) -> {
                    ctx.registers.pc.set(ctx.registers.pc.get() + ctx.branchOffset);
                    finish(ctx);
                }
        );
    }
}
