package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;
import com.jsb.nes.cpu.register.Register;

import java.util.List;

public class AccumulatorFsm extends ExecutionFsm {
    public AccumulatorFsm() {
        this.steps = List.of(
                (ctx) -> {
                    Register regA = ctx.registers.getA();
                    ctx.setData(regA.get());
                    ctx.action.accept(ctx);
                    regA.set(ctx.getData());
                },
                this::finish
        );
    }
}
