package com.jsb.nes.cpu;


import com.jsb.nes.cpu.register.Register;
import com.jsb.nes.cpu.register.Register8;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RegisterTest {

    @Test
    public void testRegister() {
        Register classUnderTest = new Register(8);

        assertEquals(0, classUnderTest.get());
        classUnderTest.set(0x33);
        assertEquals(0x33, classUnderTest.get());
        classUnderTest.increment();
        assertEquals(0x34, classUnderTest.get());
        classUnderTest.decrement();
        assertEquals(0x33, classUnderTest.get());
    }

    @Test
    public void testRegisterOverflow() {
        Register classUnderTest = new Register(8);

        classUnderTest.set(0xF55);
        assertEquals(0x55, classUnderTest.get());

        classUnderTest.set(0xFF);
        classUnderTest.increment();
        assertEquals(0, classUnderTest.get());

        classUnderTest.decrement();
        assertEquals(0xFF, classUnderTest.get());
    }

    @Test
    public void testSigned8BitRegister() {
        Register8 classUnderTest = new Register8();

        classUnderTest.set(0xA3);
        assertEquals(0xA3, classUnderTest.get());
        assertEquals(-93, classUnderTest.getSigned());
    }
}
