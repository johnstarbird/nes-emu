package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class ZeroPageStoreFsm extends ExecutionFsm {
    public ZeroPageStoreFsm() {
        this.steps = List.of(
                (ctx) -> ctx.effectiveAddressLow = fsmUtil.pcNextByte(ctx),
                this::opcodeAction,     // Performs actual write
                this::finish
        );
    }
}
