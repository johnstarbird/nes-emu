package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class AccumulatorFsm extends ExecutionFsm {
    public AccumulatorFsm() {
        this.steps = List.of(
                (ctx) -> {
                    ctx.action.accept(ctx);
                    ctx.registers.getA().set(ctx.getData());
                },
                this::finish
        );
    }
}
