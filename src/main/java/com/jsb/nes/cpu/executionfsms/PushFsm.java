package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

// Reminder:  when pushing the flags register, be sure to push the B-flag as 1.
public class PushFsm extends ExecutionFsm {
    public PushFsm() {
        this.steps = List.of(
                this::opcodeAction,
                (ctx) -> fsmUtil.pushToStack(ctx, ctx.getData()),
                this::finish
        );
    }
}
