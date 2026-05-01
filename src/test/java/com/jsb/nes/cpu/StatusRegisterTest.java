package com.jsb.nes.cpu;

import com.jsb.nes.cpu.register.StatusRegister;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StatusRegisterTest {

    private final StatusRegister classUnderTest = new StatusRegister();

    @Test
    public void testSet() {
        classUnderTest.set(0b0110_1011);
        assertEquals(0b0110_1011, classUnderTest.get());
    }

    @Test
    public void testCarry() {
        classUnderTest.set(0b0000_0001);
        assertTrue(classUnderTest.isCarry());
        assertEquals(1, classUnderTest.getCarry());

        classUnderTest.set(0b1111_1110);
        assertFalse(classUnderTest.isCarry());
        assertEquals(0, classUnderTest.getCarry());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setCarry(true);
        assertEquals(0b0010_0001, classUnderTest.get());
        classUnderTest.setCarry(false);
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testZero() {
        classUnderTest.set(0b0000_0010);
        assertTrue(classUnderTest.isZero());

        classUnderTest.set(0b1111_1101);
        assertFalse(classUnderTest.isZero());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setZero(true);
        assertEquals(0b0010_0010, classUnderTest.get());
        classUnderTest.setZero(false);
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testInterruptDisable() {
        classUnderTest.set(0b0000_0100);
        assertTrue(classUnderTest.isInterruptDisable());

        classUnderTest.set(0b1111_1011);
        assertFalse(classUnderTest.isInterruptDisable());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setInterruptDisable(true);
        assertEquals(0b0010_0100, classUnderTest.get());
        classUnderTest.setInterruptDisable(false);
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testDecimal() {
        classUnderTest.set(0b0000_1000);
        assertTrue(classUnderTest.isDecimal());

        classUnderTest.set(0b1111_0111);
        assertFalse(classUnderTest.isDecimal());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setDecimal(true);
        assertEquals(0b0010_1000, classUnderTest.get());
        classUnderTest.setDecimal(false);
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testOverflow() {
        classUnderTest.set(0b0100_0000);
        assertTrue(classUnderTest.isOverflow());

        classUnderTest.set(0b1011_1111);
        assertFalse(classUnderTest.isOverflow());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setOverflow(true);
        assertEquals(0b0110_0000, classUnderTest.get());
        classUnderTest.setOverflow(false);
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testNegative() {
        classUnderTest.set(0b1000_0000);
        assertTrue(classUnderTest.isNegative());

        classUnderTest.set(0b0111_1111);
        assertFalse(classUnderTest.isNegative());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setNegative(true);
        assertEquals(0b1010_0000, classUnderTest.get());
        classUnderTest.setNegative(false);
        assertEquals(0b0010_0000, classUnderTest.get());
    }

}
