package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class PullFsm extends ExecutionFsm {
    public PullFsm() {
        this.steps = List.of(
                (ctx) -> { },   // Next opcode, discarded
                (ctx) -> { },   // Data at SP, discarded
                (ctx) -> ctx.setData(fsmUtil.pullFromStack(ctx)),
                this::opcodeActionAndFinish
        );
    }
}
