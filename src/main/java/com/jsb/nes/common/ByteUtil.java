package com.jsb.nes.common;

public class ByteUtil {

    public int toUInt(int data) {
        return data & 0xFF;
    }

    public int toUInt(byte data) {
        return data & 0xFF;
    }
}
