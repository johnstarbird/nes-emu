package com.jsb.nes.ppu.register.internal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegisterLatchTest {

    private RegisterLatch classUnderTest;

    @BeforeEach
    public void setup() {
        classUnderTest = new RegisterLatch();
    }

    @Test
    public void testLatch() {
        // Arrange

        // Act
        boolean first = classUnderTest.isSecondWrite();
        boolean second = classUnderTest.isSecondWrite();
        boolean third = classUnderTest.isSecondWrite();

        // Assert
        assertFalse(first);
        assertTrue(second);
        assertFalse(third);
    }

    @Test
    public void testClearLatch() {
        // Arrange

        // Act
        classUnderTest.clearLatch();    // Test when latch is false
        boolean first = classUnderTest.isSecondWrite();
        classUnderTest.clearLatch();    // Test when latch is true
        boolean second = classUnderTest.isSecondWrite();

        // Assert
        assertFalse(first);
        assertFalse(second);
    }
}
