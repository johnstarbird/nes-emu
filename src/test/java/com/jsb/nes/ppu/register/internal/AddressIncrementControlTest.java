package com.jsb.nes.ppu.register.internal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AddressIncrementControlTest {

    private AddressIncrementControl classUnderTest;

    @BeforeEach
    public void setup() {
        classUnderTest = new AddressIncrementControl();
    }

    @Test
    public void testSetTo0() {
        // Arrange

        // Act
        classUnderTest.setIncrement(0);
        int value = classUnderTest.getIncrement();
        int amount = classUnderTest.getIncrementAmount();

        // Assert
        assertEquals(0, value);
        assertEquals(1, amount);
    }

    @Test
    public void testSetTo1() {
        // Arrange

        // Act
        classUnderTest.setIncrement(1);
        int value = classUnderTest.getIncrement();
        int amount = classUnderTest.getIncrementAmount();

        // Assert
        assertEquals(1, value);
        assertEquals(32, amount);
    }
}
