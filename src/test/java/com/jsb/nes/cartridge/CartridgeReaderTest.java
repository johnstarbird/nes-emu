package com.jsb.nes.cartridge;

import com.jsb.nes.common.exception.NesCartridgeDataTruncatedException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class CartridgeReaderTest {

    private static final int HEADER_LEN = 16;
    private static final int TRAINER_LEN = 512;
    private static final int TWO_PAGES_PRG_ROM_LEN = (16384 * 2);
    private static final int THREE_PAGES_CHR_ROM_LEN = (8192 * 3);
    private static final int PRG_RAM_LEN = 8192;

    CartridgeReader classUnderTest = new CartridgeReader();

    /**
     * All goes well.  Valid header, 3 pages PRG-ROM, 2 pages CHR-ROM, no trainer.
     */
    @Test
    public void happyCartridgeTest() {
        // Arrange
        int totalLength = HEADER_LEN + TWO_PAGES_PRG_ROM_LEN + THREE_PAGES_CHR_ROM_LEN;
        int prgStart = HEADER_LEN;
        int chrStart = prgStart + TWO_PAGES_PRG_ROM_LEN;
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 3, 0x21, 0x10, 0, 0, 0, 0, 0, 0, 0, 0 };

        byte[] data = new byte[totalLength];
        System.arraycopy(header, 0, data, 0, 16);
        Arrays.fill(data, prgStart, chrStart - 1, (byte) 10);     // Two PRG pages of 10s
        Arrays.fill(data, chrStart, totalLength - 1, (byte) 20);  // Three CHR pages of 20s

        // Act
        CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));

        // Assert
        CartridgeContent.HeaderData headerData = content.headerData();
        assertEquals(TWO_PAGES_PRG_ROM_LEN, headerData.prgRomSize());
        assertEquals(THREE_PAGES_CHR_ROM_LEN, headerData.chrRomSize());
        assertEquals(0x21, headerData.flags6());
        assertEquals(0x10, headerData.flags7());
        assertNull(content.trainerData());
        assertEquals(TWO_PAGES_PRG_ROM_LEN, content.prgRomData().length);
        assertEquals(THREE_PAGES_CHR_ROM_LEN, content.chrRomData().length);
        assertEquals(10, content.prgRomData()[0]);
        assertEquals(20, content.chrRomData()[0]);
    }

    /**
     * All goes well.  Valid header, trainer, 3 pages PRG-ROM, 2 pages CHR-ROM.
     */
    @Test
    public void cartridgeWithTrainerTest() {
        // Arrange
        int totalLength = HEADER_LEN + TRAINER_LEN + TWO_PAGES_PRG_ROM_LEN + THREE_PAGES_CHR_ROM_LEN;
        int trainerStart = HEADER_LEN;
        int prgStart = trainerStart + TRAINER_LEN;
        int chrStart = prgStart + TWO_PAGES_PRG_ROM_LEN;
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 3, 0x25, 0x10, 0, 0, 0, 0, 0, 0, 0, 0 };

        byte[] data = new byte[totalLength];
        System.arraycopy(header, 0, data, 0, 16);
        Arrays.fill(data, trainerStart, prgStart - 1, (byte) 5);     // Trainer-ful of 5s
        Arrays.fill(data, prgStart, chrStart - 1, (byte) 10);     // Two PRG pages of 10s
        Arrays.fill(data, chrStart, totalLength - 1, (byte) 20);  // Three CHR pages of 20s

        // Act
        CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));

        // Assert
        CartridgeContent.HeaderData headerData = content.headerData();
        assertEquals(TWO_PAGES_PRG_ROM_LEN, headerData.prgRomSize());
        assertEquals(THREE_PAGES_CHR_ROM_LEN, headerData.chrRomSize());
        assertEquals(0x25, headerData.flags6());
        assertEquals(0x10, headerData.flags7());
        assertEquals(TWO_PAGES_PRG_ROM_LEN, content.prgRomData().length);
        assertEquals(THREE_PAGES_CHR_ROM_LEN, content.chrRomData().length);
        assertEquals(5, content.trainerData()[0]);
        assertEquals(10, content.prgRomData()[0]);
        assertEquals(20, content.chrRomData()[0]);
    }

    /**
     * All goes well.  Valid header, 3 pages PRG-ROM, 2 pages CHR-ROM, no trainer.
     */
    @Test
    public void cartridgeWithChrRamTest() {
        // Arrange
        int totalLength = HEADER_LEN + TWO_PAGES_PRG_ROM_LEN;
        int prgStart = HEADER_LEN;
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 0, 0x23, 0x10, 0, 0, 0, 0, 0, 0, 0, 0 };

        byte[] data = new byte[totalLength];
        System.arraycopy(header, 0, data, 0, 16);
        Arrays.fill(data, prgStart, totalLength - 1, (byte) 10);    // Two PRG pages of 10s

        // Act
        CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));

        // Assert
        CartridgeContent.HeaderData headerData = content.headerData();
        assertEquals(TWO_PAGES_PRG_ROM_LEN, headerData.prgRomSize());
        assertEquals(0, headerData.chrRomSize());
        assertEquals(0x23, headerData.flags6());
        assertEquals(0x10, headerData.flags7());
        assertNull(content.trainerData());
        assertEquals(TWO_PAGES_PRG_ROM_LEN, content.prgRomData().length);
        assertEquals(PRG_RAM_LEN, content.chrRomData().length);
        assertEquals(10, content.prgRomData()[0]);
    }

    @Test
    public void truncatedHeaderTest() {
        // Arrange
        int totalLength = HEADER_LEN - 5;

        byte[] data = new byte[totalLength];
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 3, 0x25, 0x10, 0, 0, 0 };
        System.arraycopy(header, 0, data, 0, 11);

        // Act & Assert
        try {
            CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));
            fail("Expected data truncation exception");
        } catch (NesCartridgeDataTruncatedException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("header"));
        }
    }

    @Test
    public void truncatedTrainerTest() {
        // Arrange
        int totalLength = HEADER_LEN + TRAINER_LEN - 5;
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 3, 0x25, 0x10, 0, 0, 0, 0, 0, 0, 0, 0 };

        byte[] data = new byte[totalLength];
        System.arraycopy(header, 0, data, 0, 16);

        // Act & Assert
        try {
            CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));
            fail("Expected data truncation exception");
        } catch (NesCartridgeDataTruncatedException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("trainer"));
        }
    }

    @Test
    public void truncatedPrgRomTest() {
        // Arrange
        int totalLength = HEADER_LEN + TWO_PAGES_PRG_ROM_LEN - 5;
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 3, 0x21, 0x10, 0, 0, 0, 0, 0, 0, 0, 0 };

        byte[] data = new byte[totalLength];
        System.arraycopy(header, 0, data, 0, 16);

        // Act & Assert
        try {
            CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));
            fail("Expected data truncation exception");
        } catch (NesCartridgeDataTruncatedException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("PRG-ROM"));
        }
    }

    @Test
    public void truncatedChrRomTest() {
        // Arrange
        int totalLength = HEADER_LEN + TWO_PAGES_PRG_ROM_LEN + THREE_PAGES_CHR_ROM_LEN - 5;
        byte[] header = new byte[]{ 0x4E, 0x45, 0x53, 0x1A, 2, 3, 0x21, 0x10, 0, 0, 0, 0, 0, 0, 0, 0 };

        byte[] data = new byte[totalLength];
        System.arraycopy(header, 0, data, 0, 16);

        // Act & Assert
        try {
            CartridgeContent content = classUnderTest.read(new DataInputStream(new ByteArrayInputStream(data)));
            fail("Expected data truncation exception");
        } catch (NesCartridgeDataTruncatedException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("CHR-ROM"));
        }
    }

}
