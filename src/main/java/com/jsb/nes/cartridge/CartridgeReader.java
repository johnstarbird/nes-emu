package com.jsb.nes.cartridge;

import com.jsb.nes.common.exception.NesBadMagicNumberException;
import com.jsb.nes.common.exception.NesCartridgeDataTruncatedException;
import com.jsb.nes.common.exception.NesIOException;

import java.io.DataInputStream;
import java.io.IOException;

import static com.jsb.nes.cartridge.CartridgeHeader.*;

public class CartridgeReader {

    /**
     * Parse the cartridge data file and return a record of its contents.
     * @param stream An open stream pointing to the cartridge ROM data, starting at the beginning.
     * @return The CartridgeContent record containing all the ROM data split into easily usable chunks.
     */
    public CartridgeContent read(DataInputStream stream) {
        byte[] headerBytes = readData(stream, NesFileFormat.HEADER_SIZE, "header");
        CartridgeContent.HeaderData headerData = parseHeader(headerBytes);

        byte[] trainerBytes = null;
        if (flags6BitFields.flagFromField(Flags6.TRAINER_PRESENT, headerData.flags6())) {
            trainerBytes = readData(stream, NesFileFormat.TRAINER_SIZE, "trainer");
        }

        byte[] prgRomData = readData(stream, headerData.prgRomSize(), "PRG-ROM");

        byte[] chrRomData;
        if (headerData.chrRomSize() > 0) {
            chrRomData = readData(stream, headerData.chrRomSize(), "CHR-ROM");
        } else {
            // If CHR-ROM size is 0, it means the game uses CHR-RAM and generates its character
            // data on the fly.  It will be a single page located in the same place as the CHR-ROM
            // would be, so just allocate a buffer for it.
            chrRomData = new byte[NesFileFormat.CHR_ROM_PAGE_SIZE];
        }

        return new CartridgeContent(headerData, trainerBytes, prgRomData, chrRomData);
    }

    /**
     * Read the next section of data from the input stream representing the cartridge's
     * NES file.
     *
     * @param stream Input stream of cartridge ROM data.
     * @param expectedSize Size of data expected, in bytes.
     * @param section Name of the section being read, for error messages.
     * @return Byte array of the section contents
     */
    private byte[] readData(DataInputStream stream, int expectedSize, String section) {
        try {
            byte[] buffer = new byte[expectedSize];
            int bytesRead = stream.read(buffer);
            if (bytesRead < expectedSize) {
                throw new NesCartridgeDataTruncatedException(
                        "Expected " + expectedSize + " bytes for " + section + " but received only " + bytesRead);
            }
            return buffer;
        } catch (IOException e) {
            throw new NesIOException(e);
        }
    }

    /**
     * Validate the file header and parse off the values we care about.  Technically there are a total
     * of five flags bytes, but we only care about the first two (at least until we want to support an
     * oddball cartridge that uses the others).  The rest are either padding or a vanity signature.
     *
     * @param header The first 16 bytes of the NES file, describing the rest of the content.
     * @return The header parsed into a HeaderData record.
     */
    private CartridgeContent.HeaderData parseHeader(byte[] header) {
        // Validate magic number
        if (header[0] != MAGIC_DIGIT_0
                || header[1] != MAGIC_DIGIT_1
                || header[2] != MAGIC_DIGIT_2
                || header[3] != MAGIC_DIGIT_3) {
            throw new NesBadMagicNumberException("Bad Magic number in cartridge header", header);
        }

        // Save off the rest of the data we care about
        int prgRomSize = Byte.toUnsignedInt(header[4]) * NesFileFormat.PRG_ROM_PAGE_SIZE;
        int chrRomSize = Byte.toUnsignedInt(header[5]) * NesFileFormat.CHR_ROM_PAGE_SIZE;
        byte flags6 = header[6];
        byte flags7 = header[7];

        return new CartridgeContent.HeaderData(prgRomSize, chrRomSize, flags6, flags7);
    }

}