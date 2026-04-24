package com.jsb.nes.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ByteUtilTest {

    private ByteUtil classUnderTest = new ByteUtil();

    @Test
    public void testInt8ToUInt() {
        assertEquals(0x18, classUnderTest.toUInt((byte) 0x18));
        assertEquals(0xD3, classUnderTest.toUInt((byte) -45));
    }

    @Test
    public void testIntToUInt() {
        assertEquals(0x18, classUnderTest.toUInt(0x18));
        assertEquals(0xD3, classUnderTest.toUInt(-45));
    }
}
