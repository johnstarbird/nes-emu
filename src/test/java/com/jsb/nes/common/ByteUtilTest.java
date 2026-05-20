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

    @Test
    public void testReplaceLowByte() {
        assertEquals(0x5823, classUnderTest.replaceLowByte(0x5871, 0x23));
    }

    @Test
    public void testReplaceHighByte() {
        assertEquals(0x9373, classUnderTest.replaceHighByte(0x2F73, 0x93));

    }
}
