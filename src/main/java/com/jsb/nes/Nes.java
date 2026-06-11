package com.jsb.nes;

import com.jsb.nes.cartridge.Cartridge;
import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.Event;
import com.jsb.nes.common.events.messages.NesExitEvent;
import com.jsb.nes.common.events.messages.NesPauseEvent;
import com.jsb.nes.common.events.messages.NesResetEvent;
import com.jsb.nes.common.events.messages.NesResumeEvent;
import com.jsb.nes.cpu.Cpu;
import com.jsb.nes.ppu.Ppu;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

import static com.jsb.nes.common.events.EventType.NES_EXIT;
import static com.jsb.nes.common.events.EventType.NES_PAUSE;
import static com.jsb.nes.common.events.EventType.NES_RESET;
import static com.jsb.nes.common.events.EventType.NES_RESUME;
import static java.lang.Thread.sleep;

public class Nes implements Runnable {
    private static final int LOOP_QUANTUM = 300;

    public enum NesState {RUN, PAUSE, RESET, EXIT};
    private NesState state = NesState.RUN;
    private Thread nesThread;

    private final Cartridge cartridge;
    private final Cpu cpu;
    private final Ppu ppu;

    @Singleton
    @Inject
    public Nes(Cartridge cartridge, Cpu cpu, Ppu ppu) {
        this.cartridge = cartridge;
        this.cpu = cpu;
        this.ppu = ppu;

        NES_PAUSE.listen(Entity.SYSTEM, this::handlePauseEvent);
        NES_RESUME.listen(Entity.SYSTEM, this::handleResumeEvent);
        NES_RESET.listen(Entity.SYSTEM, this::handleResetEvent);
        NES_EXIT.listen(Entity.SYSTEM, this::handleExitEvent);
    }

    @Override
    public void run() {
        nesThread = Thread.currentThread();
        while (state != NesState.EXIT) {
            loadCartridge("/roms/game_climber.nes");
            start();
        }
    }

    public void start() {
        System.out.println("NES starting...");
        if (state == NesState.RESET) {
            cpu.reset();
            state = NesState.RUN;
        } else {
            cpu.powerOn();
        }
        while (true) {
            for (int i = 0; i < LOOP_QUANTUM; i++) {
                cpu.onTick();
                ppu.onTick();
                ppu.onTick();
            }
            try {
                // TODO: make quantum time-based to synchronize system to real clock
                sleep(0);
            } catch (InterruptedException e) {
                nesInterrupt();
                if (state == NesState.RESET || state == NesState.EXIT) {
                    break;
                }
            }
        }
    }

    private void nesInterrupt() {
        if (state == NesState.PAUSE) {
            while (true) {
                try {
                    sleep(5000);
                } catch (InterruptedException e) {
                    if (state == NesState.RUN || state == NesState.EXIT) {
                        break;
                    }
                }
            }
        }
    }

    public void handlePauseEvent(Event event) {
        if (event instanceof NesPauseEvent) {
            state = NesState.PAUSE;
            nesThread.interrupt();
        }
    }

    public void handleResumeEvent(Event event) {
        if (event instanceof NesResumeEvent) {
            state = NesState.RUN;
            nesThread.interrupt();
        }
    }

    public void handleResetEvent(Event event) {
        if (event instanceof NesResetEvent) {
            state = NesState.RESET;
            nesThread.interrupt();
        }
    }

    public void handleExitEvent(Event event) {
        if (event instanceof NesExitEvent) {
            state = NesState.EXIT;
            nesThread.interrupt();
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