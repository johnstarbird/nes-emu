package com.jsb.nes.common;

public class ByteUtil {
    public static final int BYTE_MASK = 0xFF;

    public int toUInt(int data) {
        return data & BYTE_MASK;
    }

    public int toUInt(byte data) {
        return data & BYTE_MASK;
    }

    public int lowByte(int data) {
        return data & BYTE_MASK;
    }

    public int highByte(int data) {
        return data >> 8 & BYTE_MASK;
    }

    /**
     * Build a word out of two unsigned bytes passed in as ints.  Only use this method when the
     * parameters are guaranteed to have only the low byte used; otherwise, use buildU16Safe().
     * @param highByte High byte of the word.
     * @param lowByte Low byte of the word.
     * @return An int containing the word constructed from the two input bytes.
     */
    public int buildU16(int highByte, int lowByte) {
        return (highByte << 8) | lowByte;
    }

    public int buildU16Safe(int highByte, int lowByte) {
        return (highByte & BYTE_MASK << 8) | lowByte & BYTE_MASK;
    }
}
