package com.jsb.nes.cpu.executionfsms;

import com.jsb.nes.cpu.ExecutionFsm;
import com.jsb.nes.cpu.Interrupt;
import com.jsb.nes.cpu.register.StatusRegister;

import java.util.List;

import static com.jsb.nes.cpu.register.StatusRegister.FLAG_1;

public class InterruptFsm extends ExecutionFsm {
    public InterruptFsm() {
        this.steps = List.of(
                (ctx) -> {
                    if (ctx.currentInterrupt == Interrupt.BRK) {
                        // Read PC + 1 for BRK, else PC for other interrupts, and discard result
                        ctx.registers.getPc().increment();
                    }
                },   // Read PC + 1 and discard result
                (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.getPc().get() >> 8)),     // High byte
                (ctx) -> fsmUtil.pushToStack(ctx, (ctx.registers.getPc().get() & 0xFF)),   // Low byte
                (ctx) -> {
                    // The B flag isn't actually a bit in the status register, but an internal signal
                    // in the CPU.  By pushing it with the status register, it can be used to distinguish
                    // between a BRK and an IRQ, since they both use the same interrupt vector.
                    int status = ctx.registers.getStatus().get() | FLAG_1;  // Always pushed as 1.
                    if (ctx.currentInterrupt == Interrupt.BRK) {
                        status |= StatusRegister.FLAG_B;
                    } else {
                        status &= ~StatusRegister.FLAG_B;
                    }
                    fsmUtil.pushToStack(ctx, status);
                    ctx.registers.getStatus().setInterruptDisable(true);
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
