package com.jsb.nes.common.exception;

public class NesBadMagicNumberException extends RuntimeException {

    private final byte[] header;

    public NesBadMagicNumberException(String message, byte[] header) {
        super(message);
        this.header = header;
    }

    public byte[] getHeader() {
        return header;
    }
}
