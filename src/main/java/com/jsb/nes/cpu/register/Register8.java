package com.jsb.nes.cpu.register;

/**
 * 8-bit register
 */
public class Register8 extends Register {
    public Register8() {
        super(Byte.SIZE);
    }

    public byte getSigned() {
        return (byte) get();
    }
}
