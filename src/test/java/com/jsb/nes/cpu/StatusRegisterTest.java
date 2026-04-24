package com.jsb.nes.cpu;

import com.jsb.nes.cpu.StatusRegister;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StatusRegisterTest {

    private final StatusRegister classUnderTest = new StatusRegister();

    @Test
    public void testUnusedFlagSet() {
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testSet() {
        classUnderTest.set(0x7B);
        assertEquals(0x7B, classUnderTest.get());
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
        classUnderTest.setCarry();
        assertEquals(0b0010_0001, classUnderTest.get());
        classUnderTest.clearCarry();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testZero() {
        classUnderTest.set(0b0000_0010);
        assertTrue(classUnderTest.isZero());

        classUnderTest.set(0b1111_1101);
        assertFalse(classUnderTest.isZero());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setZero();
        assertEquals(0b0010_0010, classUnderTest.get());
        classUnderTest.clearZero();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testInterruptDisable() {
        classUnderTest.set(0b0000_0100);
        assertTrue(classUnderTest.isInterruptDisable());

        classUnderTest.set(0b1111_1011);
        assertFalse(classUnderTest.isInterruptDisable());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setInterruptDisable();
        assertEquals(0b0010_0100, classUnderTest.get());
        classUnderTest.clearInterruptDisable();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testDecimal() {
        classUnderTest.set(0b0000_1000);
        assertTrue(classUnderTest.isDecimal());

        classUnderTest.set(0b1111_0111);
        assertFalse(classUnderTest.isDecimal());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setDecimal();
        assertEquals(0b0010_1000, classUnderTest.get());
        classUnderTest.clearDecimal();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testSwInterrupt() {
        classUnderTest.set(0b0001_0000);
        assertTrue(classUnderTest.isSwInterrupt());

        classUnderTest.set(0b1110_1111);
        assertFalse(classUnderTest.isSwInterrupt());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setSwInterrupt();
        assertEquals(0b0011_0000, classUnderTest.get());
        classUnderTest.clearSwInterrupt();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testOverflow() {
        classUnderTest.set(0b0100_0000);
        assertTrue(classUnderTest.isOverflow());

        classUnderTest.set(0b1011_1111);
        assertFalse(classUnderTest.isOverflow());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setOverflow();
        assertEquals(0b0110_0000, classUnderTest.get());
        classUnderTest.clearOverflow();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

    @Test
    public void testNegative() {
        classUnderTest.set(0b1000_0000);
        assertTrue(classUnderTest.isNegative());

        classUnderTest.set(0b0111_1111);
        assertFalse(classUnderTest.isNegative());

        classUnderTest.set(0b0010_0000);
        classUnderTest.setNegative();
        assertEquals(0b1010_0000, classUnderTest.get());
        classUnderTest.clearNegative();
        assertEquals(0b0010_0000, classUnderTest.get());
    }

}
