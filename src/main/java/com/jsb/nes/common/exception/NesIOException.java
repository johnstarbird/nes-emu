package com.jsb.nes.common.exception;

import java.io.IOException;

public class NesIOException extends RuntimeException {
    public NesIOException(String message) {
        super(message);
    }

    public NesIOException(IOException e) {
    }
}
