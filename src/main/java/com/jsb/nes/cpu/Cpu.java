package com.jsb.nes.cpu;

import com.jsb.nes.common.Clockable;
import jakarta.inject.Inject;

public class Cpu implements Clockable {

    @Inject
    private CpuRegisters registers;

    @Override
    public void onTick() {

    }
}
