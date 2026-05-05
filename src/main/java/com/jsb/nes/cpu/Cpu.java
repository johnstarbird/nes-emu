package com.jsb.nes.cpu;

import com.jsb.nes.common.ByteUtil;
import com.jsb.nes.common.Clockable;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.LoadCartridgeEvent;
import com.jsb.nes.common.exception.EffectiveAddressMismatchException;
import com.jsb.nes.common.exception.InvalidOpCodeException;
import com.jsb.nes.cpu.register.Register;
import com.jsb.nes.cpu.register.StatusRegister;
import jakarta.inject.Inject;

import static com.jsb.nes.common.events.EventType.LOAD_CARTRIDGE;
import static com.jsb.nes.common.events.EventType.RESET;

public class Cpu implements Clockable {

    private final CpuRegisters registers;
    private final CpuMemory memory;
    private final ExecutionContext context;
    private final ExecutionFsmMap fsmMap;

    private long tickCount;
    private long instructionCount;

    @Inject
    public Cpu(CpuRegisters registers, CpuMemory memory, ExecutionContext context, ExecutionFsmMap fsmMap) {
        this.registers = registers;
        this.memory = memory;
        this.fsmMap = fsmMap;
        this.context = context;

        // Register for events
        RESET.listen(Entity.CPU, this::handleReset);
        LOAD_CARTRIDGE.listen(Entity.CPU, this::handleCartridgeLoad);

        // Kick-start everything
        powerOn();

        // Uncomment this line for golden testing:
        registers.getPc().set(0xC000);
    }

    private void powerOn() {
        // Initialize registers
        registers.getA().set(0x00);
        registers.getX().set(0x00);
        registers.getY().set(0x00);
        registers.getPc().set(Interrupt.RES.getVector());
        registers.getSp().set((byte) -3);
        registers.getStatus().set(StatusRegister.FLAG_INTERRUPT_DISABLE);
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
     * Simulate a hard reset.  We don't go through the rigamarole of actually simulating the 6502
     * reset process.  Other than that, the NES itself actually does very little on reset.
     * @param event
     */
    private void handleReset(Event event) {
        registers.getPc().set(Interrupt.RES.getVector());
        registers.getStatus().setInterruptDisable(true);
        registers.getSp().set(registers.getSp().get() - 3);     // Decrement by 3, but don't touch stack

        // For our own record-keeping
        tickCount = 0;
        instructionCount = 0;
    }

    @Override
    public void onTick() {
        if (context.executionDone) {
            // Uncomment the next line for golden test debugging
            postDebug();

            context.clear();
            if (checkPendingInterrupt()) {
                context.currentExecutionFsm = fsmMap.get(ExecutionType.INTERRUPT);
            } else {
                decodeNextInstruction();
                instructionCount++;

                // Uncomment the next line for golden test debugging
                preDebug();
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
        System.out.printf("%04X  %-50s  A:%02X X:%02X Y:%02X P:%02X SP:%02X CYC:%d%n",
                context.dbgPc, instruction, context.dbgA, context.dbgX, context.dbgY,
                context.dbgStatus, context.dbgSp, tickCount);
    }

    private void postDebug() {
        if (context.getEffectiveAddress() != context.dbgEffectiveAddress) {
            throw new EffectiveAddressMismatchException(
                    "Addressing mode computed $%04X, but actual effective address was $%04X".formatted(
                            context.dbgEffectiveAddress, context.getEffectiveAddress()
                    ));
        }
    }
}
