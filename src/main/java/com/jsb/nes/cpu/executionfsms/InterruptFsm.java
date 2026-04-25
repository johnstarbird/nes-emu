package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;
import com.jsb.nes.cpu.Interrupt;
import com.jsb.nes.cpu.StatusRegister;

import java.util.List;

public class InterruptFsm extends ExecutionFsm {
    public InterruptFsm() {
        this.steps = List.of(
                (ctx) -> {
                    // If we're executing a BRK, we want to save the PC as pointing to the following
                    // instruction so that it doesn't execute BRK again when it returns.  For all other
                    // interrupts, the PC is pointing to the interrupted instruction, so keep it there.
                    if (ctx.currentInterrupt == Interrupt.BRK) {
                        ctx.registers.getPc().increment();
                    }
                },
                (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.getPc().get() >> 8)),     // High byte
                (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.getPc().get() & 0xFF)),   // Low byte
                (ctx) -> {
                    // The B flag isn't actually a bit in the status register, but an internal signal
                    // in the CPU.  By pushing it with the status register, it can be used to distinguish
                    // between a BRK and an IRQ, since they both use the same interrupt vector.
                    int status = ctx.registers.getStatus().get();
                    if (ctx.currentInterrupt == Interrupt.BRK) {
                        status |= StatusRegister.FLAG_B;
                    } else {
                        status &= ~StatusRegister.FLAG_B;
                    }
                    fsmUtil.pushToStack(ctx, status);
                },
                (ctx) -> ctx.setEffectiveAddressLow(ctx.memory.read(ctx.currentInterrupt.getVector())),
                (ctx) -> ctx.setEffectiveAddressHigh(ctx.memory.read(ctx.currentInterrupt.getVector() + 1)),
                (ctx) -> {
                    ctx.registers.getPc().set(ctx.getEffectiveAddress());
                    finish(ctx);
                }
        );
    }
}
