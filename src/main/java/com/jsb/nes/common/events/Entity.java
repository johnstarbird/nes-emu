package com.jsb.nes.common.events;

/**
 * Entity that can send and receive event messages
 */
public enum Entity {
    SYSTEM,
    CPU,
    PPU,
    APU,
    DMA,
    CARTRIDGE,
    TEST    // For unit testing
}
