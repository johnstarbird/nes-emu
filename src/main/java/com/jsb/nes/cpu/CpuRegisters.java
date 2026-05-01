package com.jsb.nes.cpu;

import com.google.inject.Inject;
import com.jsb.nes.cpu.register.Register16;
import com.jsb.nes.cpu.register.Register8;
import com.jsb.nes.cpu.register.StackRegister;
import com.jsb.nes.cpu.register.StatusRegister;

public class CpuRegisters {

    private final Register8 a;
    private final Register8 x;
    private final Register8 y;
    private final StackRegister sp;
    private final Register16 pc;
    private final StatusRegister status;

    @Inject
    public CpuRegisters(Register8 a, Register8 x, Register8 y, StackRegister sp, Register16 pc, StatusRegister status) {
        this.a = a;
        this.x = x;
        this.y = y;
        this.sp = sp;
        this.pc = pc;
        this.status = status;
    }

    public Register8 getA() {
        return a;
    }

    public Register8 getX() {
        return x;
    }

    public Register8 getY() {
        return y;
    }

    public StackRegister getSp() {
        return sp;
    }

    public Register16 getPc() {
        return pc;
    }

    public StatusRegister getStatus() {
        return status;
    }

}
