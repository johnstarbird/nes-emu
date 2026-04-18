package com.jsb.nes.cpu;

public class CpuRegisters {

    public final Register8 a = new Register8();
    public final Register8 x = new Register8();
    public final Register8 y = new Register8();
    public final Register8 sp = new Register8();
    public final Register16 pc = new Register16();
    public final StatusRegister status = new StatusRegister();

}
