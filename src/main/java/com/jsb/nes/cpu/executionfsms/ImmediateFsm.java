package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ImmediateFsm extends ExecutionFsm {
    public ImmediateFsm() {
        this.steps = List.of(
                (ctx) -> ctx.setData(fsmUtil.pcNextByte(ctx)),
                this::opcodeActionAndFinish
        );
    }
}
