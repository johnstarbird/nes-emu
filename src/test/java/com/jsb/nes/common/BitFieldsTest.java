package com.jsb.nes.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BitFieldsTest {

    @Test
    public void testBitField() {
        // Arrange

        enum FieldNames {
            @BitFields.BitField(offset=0, size=3) FOO,
            @BitFields.BitField(offset=4) BAR,
            @BitFields.BitField(offset=5, size=2) BAZ
        }
        BitFields<FieldNames> bitFields = new BitFields<>(FieldNames.class);

        // Act and Assert
        assertEquals(0b101, bitFields.fromField(FieldNames.FOO, 0b0000_1101));
        assertEquals(0b1, bitFields.fromField(FieldNames.BAR, 0b0011_0011));
        assertEquals(0b0, bitFields.fromField(FieldNames.BAR, 0b0010_0011));
        assertTrue(bitFields.flagFromField(FieldNames.BAR, 0b0011_0011));
        assertFalse(bitFields.flagFromField(FieldNames.BAR, 0b0010_0011));
        assertEquals(0b0, bitFields.fromField(FieldNames.BAZ, 0b1000_1111));
        assertEquals(0b10, bitFields.fromField(FieldNames.BAZ, 0b1100_1111));
    }
}
