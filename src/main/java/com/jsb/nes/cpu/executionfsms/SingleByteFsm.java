package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;

import java.util.List;

public class SingleByteFsm extends ExecutionFsm {
    public SingleByteFsm() {
        this.steps = List.of(
                this::opcodeAction,
                this::finish
        );
    }
}
