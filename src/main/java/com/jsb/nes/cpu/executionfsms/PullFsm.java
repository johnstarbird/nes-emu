package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class PullFsm extends ExecutionFsm {
    public PullFsm() {
        this.steps = List.of(
                fsmUtil::nop,   // Next opcode, discarded
                fsmUtil::nop,   // Data at SP, discarded
                (ctx) -> ctx.data = fsmUtil.pullFromStack(ctx),
                this::opcodeActionAndFinish
        );
    }
}
