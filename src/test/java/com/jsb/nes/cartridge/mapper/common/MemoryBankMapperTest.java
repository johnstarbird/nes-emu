package com.jsb.nes.cartridge.mapper.common;

import org.junit.jupiter.api.Test;

import static com.jsb.nes.cartridge.mapper.common.MemoryBankMapper.VirtualSegment;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MemoryBankMapperTest {

    /**
     *     $0000   $0200   $0400   $0600
     *   +-------+-------+-------+-------+
     *   | { 0 } |  R:0  |  R:1  | { -1} |
     *   +-------+-------+-------+-------+
     *
     *   Physical = 5 segments, R:0 = 3, R:1 = 1
     */
    @Test
    public void testSimpleMapping() {
        // Arrange
        VirtualSegment[] segments = new VirtualSegment[] {
                VirtualSegment.createFixedSegment(0x0200, 0),
                VirtualSegment.createDynamicSegment(0x0200, "R0"),
                VirtualSegment.createDynamicSegment(0x0200, "R1"),
                VirtualSegment.createFixedSegment(0x0200, -1)
        };

        // Act
        MemoryBankMapper classUnderTest = new MemoryBankMapper(0x0A00, 0x0200, segments);
        classUnderTest.updateRegister("R0", 3);
        classUnderTest.updateRegister("R1", 1);
        int addr1 = classUnderTest.mapAddress(0x0123);
        int addr2 = classUnderTest.mapAddress(0x03FF);
        int addr3 = classUnderTest.mapAddress(0x0400);
        int addr4 = classUnderTest.mapAddress(0x07AB);

        // Assert
        assertEquals(0x0123, addr1);
        assertEquals(0x07FF, addr2);
        assertEquals(0x0200, addr3);
        assertEquals(0x09AB, addr4);
    }

    /**
     *     $0000   $0200   $0400   $0600
     *   +-------+-------+-------+-------+
     *   | { 0 } |      R:0      |  R:1  |
     *   +-------+-------+-------+-------+
     *
     *   Physical = 6 segments, R:0 = 3, R:1 = 1
     *   R:0 should map to segments 2 and 3 (0-based)
     */
    @Test
    public void testWideSegment() {
        // Arrange
        VirtualSegment[] segments = new VirtualSegment[] {
                VirtualSegment.createFixedSegment(0x0200, 0),
                VirtualSegment.createDynamicSegment(0x0400, "R0"),
                VirtualSegment.createDynamicSegment(0x0200, "R1")
        };

        // Act
        MemoryBankMapper classUnderTest = new MemoryBankMapper(0x0A00, 0x0200, segments);
        classUnderTest.updateRegister("R0", 3);
        classUnderTest.updateRegister("R1", 1);
        int addr1 = classUnderTest.mapAddress(0x0123);
        int addr2 = classUnderTest.mapAddress(0x0200);
        int addr3 = classUnderTest.mapAddress(0x0422);
        int addr4 = classUnderTest.mapAddress(0x07AB);

        // Assert
        assertEquals(0x0123, addr1);
        assertEquals(0x0400, addr2);
        assertEquals(0x0622, addr3);
        assertEquals(0x03AB, addr4);
    }

    /**
     *     $0000   $0200   $0400   $0600
     *   +-------+-------+-------+-------+
     *   |              R:0              |
     *   +-------+-------+-------+-------+
     *
     *   Physical = 8 segments, R:0 = 3, R:1 = 1
     *   R:0 should map to segments 4-7 (0-based)
     */
    @Test
    public void testOneWideSegment() {
        // Arrange
        VirtualSegment[] segments = new VirtualSegment[] {
                VirtualSegment.createDynamicSegment(0x0800, "R0")
        };

        // Act
        MemoryBankMapper classUnderTest = new MemoryBankMapper(0x0A00, 0x0200, segments);
        classUnderTest.updateRegister("R0", 4);
        int addr = classUnderTest.mapAddress(0x0310);

        // Assert
        assertEquals(0x0B10, addr);
    }

}
