package com.jsb.nes.ppu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
public class DotSchedulerTest {

    private Runnable[] handlers;

    private DotScheduler classUnderTest;

    @BeforeEach
    public void setup() {
        classUnderTest = new DotScheduler();
        handlers = new Runnable[10];

        // Create 10 mock handlers, firing every tenth dot from 10 to 100.
        // Remember that handler 0 fires on 10, 1 on 20, etc.
        for (int i = 0; i < 10; i++) {
            handlers[i] = mock(Runnable.class);
            classUnderTest.schedule((i+1) * 10, handlers[i]);
        }
    }

    @Test
    public void testBasicRun() {
        // Arrange

        // Act
        classUnderTest.runHandlersForDot(5);
        classUnderTest.runHandlersForDot(10);
        classUnderTest.runHandlersForDot(20);
        classUnderTest.runHandlersForDot(55);

        // Assert
        @SuppressWarnings("ConfusingArgumentToVarargsMethod")
        InOrder inOrder = inOrder(handlers);
        for (int i = 0; i < 5; i++) {
            inOrder.verify(handlers[i]).run();
        }
        for (int i = 5; i < 10; i++) {
            verifyNoInteractions(handlers[i]);
        }
    }

    @Test
    public void testOneShotAtNextDot() {
        // Arrange
        Runnable oneShotHandler = mock(Runnable.class);

        // Act
        classUnderTest.runHandlersForDot(10);
        classUnderTest.runHandlersForDot(20);
        classUnderTest.scheduleOneShot(25, oneShotHandler);
        classUnderTest.runHandlersForDot(25);
        classUnderTest.runHandlersForDot(40);

        // Assert
        @SuppressWarnings("ConfusingArgumentToVarargsMethod")
        InOrder inOrder = inOrder(addToHandlersArray(oneShotHandler, handlers));
        inOrder.verify(handlers[0]).run();
        inOrder.verify(handlers[1]).run();
        inOrder.verify(oneShotHandler).run();
        inOrder.verify(handlers[2]).run();
        inOrder.verify(handlers[3]).run();

        for (int i = 4; i < 10; i++) {
            verifyNoInteractions(handlers[i]);
        }
    }

    @Test
    public void testOneShotAtLaterDot() {
        // Arrange
        Runnable oneShotHandler = mock(Runnable.class);

        // Act
        classUnderTest.runHandlersForDot(10);
        classUnderTest.runHandlersForDot(20);
        classUnderTest.scheduleOneShot(45, oneShotHandler);
        classUnderTest.runHandlersForDot(30);
        classUnderTest.runHandlersForDot(40);
        classUnderTest.runHandlersForDot(45);
        classUnderTest.runHandlersForDot(50);

        // Assert
        @SuppressWarnings("ConfusingArgumentToVarargsMethod")
        InOrder inOrder = inOrder(addToHandlersArray(oneShotHandler, handlers));
        for (int i = 0; i < 4; i++) {
            inOrder.verify(handlers[i]).run();
        }
        inOrder.verify(oneShotHandler).run();
        inOrder.verify(handlers[4]).run();

        for (int i = 5; i < 10; i++) {
            verifyNoInteractions(handlers[i]);
        }
    }

    @Test
    public void testOneShotAtFirstDot() {
        // Arrange
        Runnable oneShotHandler = mock(Runnable.class);

        // Act
        classUnderTest.scheduleOneShot(5, oneShotHandler);
        classUnderTest.runHandlersForDot(10);
        classUnderTest.runHandlersForDot(20);

        // Assert
        @SuppressWarnings("ConfusingArgumentToVarargsMethod")
        InOrder inOrder = inOrder(addToHandlersArray(oneShotHandler, handlers));
        inOrder.verify(oneShotHandler).run();
        inOrder.verify(handlers[0]).run();
        inOrder.verify(handlers[1]).run();

        for (int i = 2; i < 10; i++) {
            verifyNoInteractions(handlers[i]);
        }
    }

    @Test
    public void testOneShotAtLastDot() {
        // Arrange
        Runnable oneShotHandler = mock(Runnable.class);

        // Act
        classUnderTest.scheduleOneShot(110, oneShotHandler);
        classUnderTest.runHandlersForDot(10);
        classUnderTest.runHandlersForDot(20);
        classUnderTest.runHandlersForDot(30);
        classUnderTest.runHandlersForDot(110);

        // Assert
        @SuppressWarnings("ConfusingArgumentToVarargsMethod")
        InOrder inOrder = inOrder(addToHandlersArray(oneShotHandler, handlers));

        for (int i = 0; i < 10; i++) {
            inOrder.verify(handlers[i]).run();
        }
        inOrder.verify(oneShotHandler).run();
    }

    @Test
    public void testOneShotRunsOnlyOnce() {
        // Arrange
        Runnable oneShotHandler = mock(Runnable.class);

        // Act
        classUnderTest.scheduleOneShot(45, oneShotHandler);
        for (int i = 10; i <= 100; i += 10) {
            classUnderTest.runHandlersForDot(i);
        }
        for (int i = 10; i <= 100; i += 10) {
            classUnderTest.runHandlersForDot(i);
        }

        // Assert
        @SuppressWarnings("ConfusingArgumentToVarargsMethod")
        InOrder inOrder = inOrder(addToHandlersArray(oneShotHandler, handlers));

        for (int i = 0; i < 4; i++) {
            inOrder.verify(handlers[i]).run();
        }
        inOrder.verify(oneShotHandler).run();
        for (int i = 4; i < 10; i++) {
            inOrder.verify(handlers[i]).run();
        }
        for (int i = 4; i < 10; i++) {
            inOrder.verify(handlers[i]).run();
        }

        verifyNoMoreInteractions(oneShotHandler);
    }

    // Gets around the annoyance of wanting to pass a single value plus an array into
    // a varargs.  Apache commons does this, but I don't want to include it here.
    private Runnable[] addToHandlersArray(Runnable handler, Runnable[] handlers) {
        return Stream.concat(Stream.of(handler), Stream.of(handlers)).toArray(Runnable[]::new);
    }
}
