package com.jsb.nes.cpu;

import com.jsb.nes.cpu.register.StackRegister;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StackRegisterTest {

    private final StackRegister classUnderTest = new StackRegister();

    @Test
    public void testInit() {
        assertEquals(0xFF, classUnderTest.get());
    }

    @Test
    public void testAddress() {
        classUnderTest.set(0x80);
        assertEquals(0x180, classUnderTest.getAddress());
    }

    @Test
    public void testGetAddressThenDecrement() {
        // Testing push use case
        classUnderTest.set(0x77);
        assertEquals(0x177, classUnderTest.getAddressThenDecrement());
        assertEquals(0x76, classUnderTest.get());
    }

    @Test
    public void testGetAddressWithIncrement() {
        // Testing pop use case
        classUnderTest.set(0x66);
        assertEquals(0x167, classUnderTest.getAddressWithIncrement());
        assertEquals(0x67, classUnderTest.get());
    }
}
