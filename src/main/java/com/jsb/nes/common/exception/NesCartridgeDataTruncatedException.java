package com.jsb.nes.common.exception;

public class NesCartridgeDataTruncatedException extends RuntimeException {
    public NesCartridgeDataTruncatedException(String message) {
        super(message);
    }
}
