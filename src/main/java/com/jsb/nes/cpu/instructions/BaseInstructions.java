package com.jsb.nes.cpu.instructions;

import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.register.StatusRegister;

public abstract class BaseInstructions {

    protected static final int BIT_6 = 0b0100_0000;
    protected static final int BIT_7 = 0b1000_0000;
    protected static final int OVERFLOW_BIT = 0x100;    // Bit overflow from low byte, typically indicates a carry
    protected static final int BYTE_MASK = 0xFF;

    protected static void updateNegativeAndZero(ExecutionContext context, int value) {
        StatusRegister status = context.registers.getStatus();
        status.setNegative((value & 0x80) != 0);
        status.setZero(value == 0);
    }
}
