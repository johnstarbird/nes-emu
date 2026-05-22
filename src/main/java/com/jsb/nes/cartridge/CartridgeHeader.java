package com.jsb.nes.cartridge;

import com.jsb.nes.common.BitFields;

/**
 * Format for the header bytes of the NES cartridge.  Technically, there are 16 bytes, but
 * most of the ones used after the 8th byte are rarely used.  I'll implement them if I ever
 * have need to, but I doubt it.
 */
public class CartridgeHeader {

    /*
     * Magic constant at the start of the cartridge header
     */
    public static final byte MAGIC_DIGIT_0 = 0x4E;   // N
    public static final byte MAGIC_DIGIT_1 = 0x45;   // E
    public static final byte MAGIC_DIGIT_2 = 0x53;   // S
    public static final byte MAGIC_DIGIT_3 = 0x1A;   // MS-DOS EOF

    /*
     * Flags 6 bit interpretation, from byte 6 (starting at 0) of NES header format
     */
    public enum Flags6 {
        @BitFields.BitField(offset=0) NAMETABLE_ARRANGEMENT,    // 0 = Vertical, 1 = Horizontal
        @BitFields.BitField(offset=1) USES_PRG_RAM,
        @BitFields.BitField(offset=2) TRAINER_PRESENT,
        @BitFields.BitField(offset=3) ALTERNATIVE_ARRANGEMENT,   // Ignore bit 0, mapper defines arrangement
        @BitFields.BitField(offset=4, size=4) MAPPER_ID_LOW_NYBBLE
    }
    public static final BitFields<Flags6> flags6BitFields = new BitFields<>(Flags6.class);

    /*
     * Flags 7 bit interpretation, from byte 7 (starting at 0) of NES header format
     */
    public enum Flags7 {
        @BitFields.BitField(offset=0) VS_UNISYSTEM,     // Not emulated here
        @BitFields.BitField(offset=1) PLAYCHOICE_10,    // Not emulated here
        @BitFields.BitField(offset=2, size=2) NES_2_0,  // If 2, header is NES 2.0 format.
        @BitFields.BitField(offset=4, size=4) MAPPER_ID_HIGH_NYBBLE
    }
    public static final BitFields<Flags7> flags7BitFields = new BitFields<>(Flags7.class);


}
