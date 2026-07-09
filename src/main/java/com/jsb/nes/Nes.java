package com.jsb.nes;

import com.jsb.nes.cartridge.Cartridge;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.QueuedEventHandler;
import com.jsb.nes.cpu.Cpu;
import com.jsb.nes.ppu.Ppu;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumSet;

import static com.jsb.nes.common.events.EventType.NES_EXIT;
import static com.jsb.nes.common.events.EventType.NES_PAUSE;
import static com.jsb.nes.common.events.EventType.NES_RESET;
import static com.jsb.nes.common.events.EventType.NES_RESUME;
import static java.lang.Thread.sleep;

public class Nes implements Runnable {
    private static final long CPU_CYCLES_PER_SECOND = 1_789_773;
    private static final long QUANTA_PER_SECOND = 180;  // How many times per second we sleep
    private static final long CPU_CYCLES_PER_QUANTUM = CPU_CYCLES_PER_SECOND / QUANTA_PER_SECOND;
    private static final long NANOS_PER_QUANTUM = 1_000_000_000 / QUANTA_PER_SECOND;

    public enum NesState {RUN, PAUSE, RESET, EXIT};
    private enum NesEventRequest {LOAD, SAVE, RESTORE, PAUSE, RUN, RESET, EXIT};
    private NesState state = NesState.RUN;
    private final EnumSet<NesEventRequest> eventRequests = EnumSet.noneOf(NesEventRequest.class);

    private final Cartridge cartridge;
    private final Cpu cpu;
    private final Ppu ppu;
    private final QueuedEventHandler queuedEventHandler;

    @Singleton
    @Inject
    public Nes(Cartridge cartridge, Cpu cpu, Ppu ppu, QueuedEventHandler queuedEventHandler) {
        this.cartridge = cartridge;
        this.cpu = cpu;
        this.ppu = ppu;
        this.queuedEventHandler = queuedEventHandler;

        NES_PAUSE.listen(Entity.SYSTEM, this::handleEvent);
        NES_RESUME.listen(Entity.SYSTEM, this::handleEvent);
        NES_RESET.listen(Entity.SYSTEM, this::handleEvent);
        NES_EXIT.listen(Entity.SYSTEM, this::handleEvent);
    }

    @Override
    public void run() {
//        loadCartridge("/roms/SuperTiltBro.nes");
//        loadCartridge("/roms/240p_test_suite.nes");
//        loadCartridge("/roms/ppu_split_statusbar.nes");
//        loadCartridge("/roms/game_climber.nes");  // Mapper 0
//        loadCartridge("/roms/bomberman.nes");     // Mapper 0
//        loadCartridge("/roms/scroll.nes");  // Mapper 1
        loadCartridge("/roms/SuperMarioBros.nes");  // Mapper 0
//        loadCartridge("/roms/ppu_sprite0hit.nes");
        start();
    }

    public void start() {
        System.out.println("NES starting...");
        cpu.powerOn();
        // Expected current nano-time.  Used to sync to expected quantum.
        long targetNanos = System.nanoTime();

        while (state != NesState.EXIT) {
            if (state == NesState.RUN) {
                for (int i = 0; i < CPU_CYCLES_PER_QUANTUM; i++) {
                    cpu.onTick();
                    ppu.onTick();
                    ppu.onTick();
                    ppu.onTick();
                }
            }

            handleDeferredEvents();
            targetNanos += NANOS_PER_QUANTUM;
            while (true) {
                long catchupNanos = targetNanos - System.nanoTime();
                if (catchupNanos < 0) {
//                    System.out.println("Fell behind!");
                    catchupNanos = 0;
                }
                long millis = catchupNanos / 1_000_000;
                int leftoverNanos = (int) (catchupNanos % 1_000_000);
                try {
                    sleep(millis, leftoverNanos);
                    break;
                } catch (InterruptedException e) {
                    // Shouldn't have interrupts here.
                }
            }
        }
    }

    private void handleDeferredEvents() {
        queuedEventHandler.resendEvents();

        // These handlers are ordered such that if more than one changes the state, the
        // one closest to the end has precedence.
        if (eventRequests.remove(NesEventRequest.RUN)) {
            state = NesState.RUN;
        }

        if (eventRequests.remove(NesEventRequest.PAUSE)) {
            state = NesState.PAUSE;
        }

        if (eventRequests.remove(NesEventRequest.RESET)) {
            cpu.reset();
            ppu.reset();
            state = NesState.RUN;
        }

        if (eventRequests.remove(NesEventRequest.EXIT)) {
            state = NesState.EXIT;
        }
    }

    public void handleEvent(Event event) {
        switch (event.eventType) {
            case NES_PAUSE -> {
                eventRequests.add(NesEventRequest.PAUSE);
                eventRequests.remove(NesEventRequest.RUN);
            }
            case NES_RESUME -> {
                eventRequests.add(NesEventRequest.RUN);
                eventRequests.remove(NesEventRequest.PAUSE);
            }
            case NES_RESET -> eventRequests.add(NesEventRequest.RESET);
            case NES_EXIT -> eventRequests.add(NesEventRequest.EXIT);
        }
    }

    private void loadCartridge(String resource) {
        try (InputStream is = this.getClass().getResourceAsStream(resource)) {
            if (is == null) {
                System.out.println("Cartridge not found");
                return;
            }
            cartridge.load(new DataInputStream(is));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * This was for running the NES test in isolation.  I'll probably delete it later.
     */
    public void startNesTest() {

        try (InputStream is = this.getClass().getResourceAsStream("/roms/nestest.nes")) {
            if (is == null) {
                System.out.println("Cartridge not found");
                return;
            }
            cartridge.load(new DataInputStream(is));

            for (int trials = 0; trials < 1000; trials++) {
                long startMs = System.currentTimeMillis();
                long startTime = System.nanoTime();

                for (int i = 0; i < 14568; i++) {
                    cpu.onTick();
                }

                long endTime = System.nanoTime();
                long endMs = System.currentTimeMillis();

                long elapsedNanos = endTime - startTime;
                System.out.printf("Ran 14575 cycles in %,d nanoSeconds\n", elapsedNanos);
                System.out.printf("That's like 1,789,773 cycles in %,d nanoseconds\n", elapsedNanos * 1789773 / 14568);
                System.out.printf("Or %,d nanoseconds per cycle\n", elapsedNanos / 14568);
                System.out.printf("%d ms elapsed\n\n\n", endMs - startMs);

                cpu.restartTest();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Hello, world!");
    }
}