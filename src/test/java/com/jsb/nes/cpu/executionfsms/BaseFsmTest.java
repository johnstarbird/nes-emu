package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.cpu.CpuMemory;
import com.jsb.nes.cpu.CpuRegisters;
import com.jsb.nes.cpu.ExecutionContext;
import com.jsb.nes.cpu.ExecutionFsm;
import com.jsb.nes.cpu.Register16;
import com.jsb.nes.cpu.Register8;
import com.jsb.nes.cpu.StackRegister;
import com.jsb.nes.cpu.StatusRegister;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;

import java.util.function.Consumer;

import static org.mockito.Mockito.when;

public class BaseFsmTest {

    protected static final int MAX_CYCLE_COUNT = 10;    // To prevent runaways

    protected ExecutionContext context;

    @Mock protected CpuRegisters registers;
    @Mock protected Register8 regA;
    @Mock protected Register8 regX;
    @Mock protected Register8 regY;
    @Mock protected StackRegister regSp;
    @Mock protected Register16 regPc;
    @Mock protected StatusRegister regStatus;
    @Mock protected CpuMemory memory;
    @Mock protected FsmUtil fsmUtil;
    @Mock protected Consumer<ExecutionContext> action;

    @BeforeEach
    public void setup() {
        ByteUtil byteUtil = new ByteUtil();
        context = new ExecutionContext(registers, memory, byteUtil);
        context.action = action;
    }

    /**
     * Run the FSM until the "done" flag in the context is set.  Go a maximum of 10 steps, in
     * case the FSM fails to set the flag.
     * @param classUnderTest The FSM being tested
     * @param context The context used to run the FSM.
     * @return The actual number of cycles that ran.
     */
    protected int runCycles(ExecutionFsm classUnderTest, ExecutionContext context) {
        int cycleCount = 0;
        while (!context.executionDone && cycleCount < MAX_CYCLE_COUNT) {
            classUnderTest.step(context);
            cycleCount++;
        }
        return cycleCount;
    }
}
