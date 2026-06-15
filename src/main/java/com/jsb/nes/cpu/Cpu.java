package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.Clockable;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.messages.LoadCartridgeEvent;
import com.jsb.nes.common.events.messages.VBlankEvent;
import com.jsb.nes.common.exception.EffectiveAddressMismatchException;
import com.jsb.nes.common.exception.InvalidOpCodeException;
import com.jsb.nes.common.exception.NesException;
import com.jsb.nes.common.Register;
import jakarta.inject.Inject;

import java.io.InputStream;
import java.util.Scanner;

import static com.jsb.nes.common.events.EventType.LOAD_CARTRIDGE;
import static com.jsb.nes.common.events.EventType.NES_RESET;
import static com.jsb.nes.common.events.EventType.OAM_DMA_FINISHED;
import static com.jsb.nes.common.events.EventType.OAM_DMA_STARTED;
import static com.jsb.nes.common.events.EventType.VBLANK;
import static com.jsb.nes.cpu.Instruction.RTI;
import static com.jsb.nes.cpu.Instruction.RTS;
import static com.jsb.nes.cpu.register.StatusRegister.*;

public class Cpu implements Clockable {

    private static int instanceCount = 0;

    private final CpuRegisters registers;
    private final CpuMemory memory;
    private final ExecutionContext context;
    private final ExecutionFsmMap fsmMap;
    private final OamDma oamDma;

    private long tickCount;
    private long instructionCount;
    private boolean oamDmaFlag = false;
    private Scanner goldenScanner;

    @Inject
    public Cpu(CpuRegisters registers, CpuMemory memory, ExecutionFsmMap fsmMap, ByteUtil byteUtil, OamDma oamDma) {
        System.out.printf("Creating instance %d of %s%n", ++instanceCount, getClass().getSimpleName());
        this.registers = registers;
        this.memory = memory;
        this.fsmMap = fsmMap;
        this.oamDma = oamDma;
        this.context = new ExecutionContext(registers, memory, byteUtil);

        // Register for events
        LOAD_CARTRIDGE.listen(Entity.CPU, this::handleCartridgeLoad);
        VBLANK.listen(Entity.CPU, this::handleVBlank);
        OAM_DMA_STARTED.listen(Entity.CPU, this::handleOamStarted);
        OAM_DMA_FINISHED.listen(Entity.CPU, this::handleOamFinished);

        // Uncomment this line for golden testing:
        // initGoldenTest();
    }

    public void powerOn() {
        // Initialize registers
        int startAddr = memory.readUnsigned(Interrupt.RES.getVector())
                | memory.readUnsigned(Interrupt.RES.getVector() + 1) << 8;
        registers.getA().set(0x00);
        registers.getX().set(0x00);
        registers.getY().set(0x00);
        registers.getPc().set(startAddr);
        registers.getSp().set((byte) -3);
        registers.getStatus().set(FLAG_INTERRUPT_DISABLE);

        context.executionDone = true;  // To prime the state machine for the first cycle.
    }

    /**
     * Simulate a hard reset.  We don't go through the rigamarole of actually simulating the 6502
     * reset process.  Other than that, the NES itself actually does very little on reset.
     */
    public void reset() {
        int startAddr = memory.readUnsigned(Interrupt.RES.getVector())
                | memory.readUnsigned(Interrupt.RES.getVector() + 1) << 8;
        registers.getPc().set(startAddr);
        registers.getStatus().setInterruptDisable(true);
        registers.getSp().set(registers.getSp().get() - 3);     // Decrement by 3, but don't touch stack

        context.currentExecutionFsm.abort(context);
        context.executionDone = true;  // To prime the state machine for the first cycle.

        // For our own record-keeping
        tickCount = 0;
        instructionCount = 0;
    }

    /**
     * On cartridge load, set the memory mapping to the cartridge's mapper
     * @param event Load-cartridge event
     */
    private void handleCartridgeLoad(Event event) {
        if (event instanceof LoadCartridgeEvent loadCartridgeEvent) {
            memory.setPrgHandlers(loadCartridgeEvent.prgRead, loadCartridgeEvent.prgWrite);
        }
    }

    /**
     * Trigger an NMI when the VBlank event fires
     * @param event VBlank event
     */
    private void handleVBlank(Event event) {
        if (event instanceof VBlankEvent) {
            context.nmiPending = true;
        }
    }

    private void handleOamStarted(Event event) {
        oamDmaFlag = true;
    }

    private void handleOamFinished(Event event) {
        oamDmaFlag = false;
    }

    @Override
    public void onTick() {
        if (context.executionDone) {
            // Uncomment the next line for golden test debugging
            // postDebug();

            if (oamDmaFlag) {
                // We're in the middle of OAM DMA, so CPU is suspended until it finishes.
                oamDma.onTick();
                return;
            }

            context.clear();
            if (checkPendingInterrupt()) {
                context.currentExecutionFsm = fsmMap.get(ExecutionType.INTERRUPT);
            } else {
                decodeNextInstruction();
                instructionCount++;

                // Uncomment the next line for debug tracing to console
                // trace();

                // Uncomment the next line for golden test debugging
                // preDebug();
            }
        }

        context.currentExecutionFsm.step(context);
        tickCount++;
    }

    private boolean checkPendingInterrupt() {
        if (context.nmiPending) {
            context.nmiPending = false;
            context.currentInterrupt = Interrupt.NMI;
        } else if (context.irqPending) {
            context.irqPending = false;
            context.currentInterrupt = Interrupt.IRQ;
        }
        return context.currentInterrupt != Interrupt.NONE;
    }

    private void decodeNextInstruction() {
        final Register pc = registers.getPc();
        int nextInstruction = memory.readUnsigned(pc.get());
        pc.increment();
        OpCode opCode = OpCode.get(nextInstruction);
        if (opCode == null) {
            throw new InvalidOpCodeException("Unimplemented opcode: %#02X".formatted(nextInstruction));
        }

        context.currentExecutionFsm = fsmMap.get(opCode.executionType);
        context.action = opCode.instruction.actionMethod;
        if (opCode.instruction == Instruction.BRK) {
            // Special case
            context.currentInterrupt = Interrupt.BRK;
        }
    }

    // Print the current instruction and state to the console.  Turned off by default.

    private void trace() {
        context.dbgA = registers.getA().get();
        context.dbgX = registers.getX().get();
        context.dbgY = registers.getY().get();
        context.dbgSp = registers.getSp().get();
        context.dbgStatus = registers.getStatus().get();
        int pc = registers.getPc().get() - 1;     // Since we already incremented it

        context.dbgOpcode = memory.readUnsigned(pc);
        context.dbgPc = pc;
        context.dbgPlus1 = memory.readUnsigned(pc + 1);
        context.dbgPlus2 = memory.readUnsigned(pc + 2);

        String instruction = OpCode.get(context.dbgOpcode).executionType.addressMode.formatInstruction(context);
        System.out.printf("%8d   %04X  %-40s  A:%02X X:%02X Y:%02X P:%02X SP:%02X CYC:%d\n",
                instructionCount, pc, instruction, registers.getA().get(), registers.getX().get(),
                registers.getY().get(), registers.getStatus().get() | FLAG_1, registers.getSp().get(), tickCount);
    }

    // All the stuff below this is for running the golden test.  It's a bit hacky, so I may
    // either clean it up or get rid of it (now that things are working)

    public void restartTest() {
        powerOn();
        registers.getPc().set(0xC000);
    }

    private void initGoldenTest() {
        registers.getPc().set(0xC000);
        tickCount = 7;  // I guess it assumes that it starts with an RTI
        InputStream gs = this.getClass().getResourceAsStream("/golden.log");
        if (gs == null) {
            throw new NesException("Golden test log not found");
        }
        goldenScanner = new Scanner(gs);
    }

    private void preDebug() {
        // Save off the state before instruction execution.  Since we don't have everything we need,
        // and some of what we need will be destroyed after execution, we'll make do with what we can.
        // Compute the effective address beforehand, and save the content. Then compare the effective
        // address that the instruction computed afterward, and if it disagrees with our precomputed
        // address, throw an exception.
        context.dbgA = registers.getA().get();
        context.dbgX = registers.getX().get();
        context.dbgY = registers.getY().get();
        context.dbgSp = registers.getSp().get();
        context.dbgStatus = registers.getStatus().get();
        int pc = registers.getPc().get() - 1;     // Since we already incremented it
        context.dbgPc = pc;

        context.dbgOpcode = memory.readUnsigned(pc);
        context.dbgPlus1 = memory.readUnsigned(pc + 1);
        context.dbgPlus2 = memory.readUnsigned(pc + 2);

        String instruction = OpCode.get(context.dbgOpcode).executionType.addressMode.formatInstruction(context);
        String testLine = "%04X  %-40s  A:%02X X:%02X Y:%02X P:%02X SP:%02X CYC:%d".formatted(
                context.dbgPc, instruction, context.dbgA, context.dbgX, context.dbgY,
                context.dbgStatus | FLAG_1, context.dbgSp, tickCount);
        String goldenLine = goldenScanner.nextLine();
        if (testLine.equals(goldenLine)) {
            System.out.printf("%4d  %s\n", instructionCount, testLine);
        } else {
            System.out.printf("\nDiscrepancy in golden test at line %d:\nExpected: %s\nReceived: %s\n",
                    instructionCount, goldenLine, testLine);
            throw new NesException("Golden test failed");
        }
    }

    private void postDebug() {
        Instruction instruction = OpCode.get(context.dbgOpcode).instruction;
        if (instruction != RTS && instruction != RTI
                && context.getEffectiveAddress() != context.dbgEffectiveAddress) {
            // Skip RTS and RTI since we don't compute the effective address for immediate
            // addressing mode.  If the actual effective address is somehow wrong, then the
            // PC will be incorrect on the next instruction and fail.
            throw new EffectiveAddressMismatchException(
                    "Addressing mode computed $%04X, but actual effective address was $%04X".formatted(
                            context.dbgEffectiveAddress, context.getEffectiveAddress()));
        }

        if (instructionCount == 5003) {
            throw new RuntimeException("Test successful");
        }
    }
}
