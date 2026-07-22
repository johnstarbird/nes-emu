package com.jsb.nes.cartridge.mapper;

import com.jsb.nes.common.events.Entity;
import com.jsb.nes.common.events.EventType;
import com.jsb.nes.common.events.messages.SetMirroringEvent;
import com.jsb.nes.ppu.NameTableMirror;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class Mapper1_MMC1Test {

    private static final int BANK_16K = 0x4000;
    private static final int BANK_4K = 0x1000;

    private byte[] prgRam, chrRam;

    private Mapper1_MMC1 classUnderTest;

    @Test
    public void testPrgRom1Mapping() {
        // Arrange
        createMapper(16 * BANK_16K, 32 * BANK_4K);
        prgRam[0x14044] = 123;   // Bank 2 of 32K bank, upper half

        // Act
        writeRegister(0x8ABC, 0b0_0000);   // PRG Mode = 1
        writeRegister(0xE987, 0b0_0100);   // Bank 2, after right shifting by 1
        int value = classUnderTest.prgRead(0xC044);

        // Assert
        assertEquals(123, value);
    }

    @Test
    public void testPrgRom2Mapping() {
        // Arrange
        createMapper(12 * BANK_16K, 32 * BANK_4K);
        prgRam[0x3156] = 75;    // Bank 0
        prgRam[0x1A222] = 99;   // Bank 6

        // Act
        writeRegister(0x8ABC, 0b0_1000);   // PRG Mode = 2
        writeRegister(0xE987, 0b0_0110);   // Bank 6
        int fixedBankValue = classUnderTest.prgRead(0xB156);
        int switchedBankValue = classUnderTest.prgRead(0xE222);

        // Assert
        assertEquals(75, fixedBankValue);
        assertEquals(99, switchedBankValue);
    }

    @Test
    public void testPrgRom3Mapping() {
        // Arrange
        createMapper(12 * BANK_16K, 32 * BANK_4K);
        prgRam[0x12345] = 10;    // Bank 4
        prgRam[0x2FFF0] = 20;    // Bank 11

        // Act
        writeRegister(0x8ABC, 0b0_1100);   // PRG Mode = 3
        writeRegister(0xE987, 0b0_0100);   // Bank 4
        int switchedBankValue = classUnderTest.prgRead(0xA345);
        int fixedBankValue = classUnderTest.prgRead(0xFFF0);

        // Assert
        assertEquals(10, switchedBankValue);
        assertEquals(20, fixedBankValue);
    }

    @Test
    public void testChrRom1Mapping() {
        // Arrange
        createMapper(16 * BANK_16K, 32 * BANK_4K);
        chrRam[0xA201] = 33;    // Bank 5 of 8K bank, first chr page
        chrRam[0xB102] = 44;    // Bank 5, second chr page

        // Act
        writeRegister(0x8123, 0b0_0000);   // Chr Mode = 1
        writeRegister(0xA000, 0b0_1010);   // Bank 5, after right shifting by 1
        int bank1Value = classUnderTest.chrRead(0x0201);
        int bank2Value = classUnderTest.chrRead(0x1102);

        // Assert
        assertEquals(33, bank1Value);
        assertEquals(44, bank2Value);
    }

    @Test
    public void testChrRom2Mapping() {
        // Arrange
        createMapper(16 * BANK_16K, 32 * BANK_4K);
        chrRam[0x14333] = 95;   // Bank 20
        chrRam[0x3002] = 84;    // Bank 3

        // Act
        writeRegister(0x8123, 0b1_0000);   // Chr Mode = 2
        writeRegister(0xA000, 0b1_0100);   // Bank 20
        writeRegister(0xC000, 0b0_0011);   // Bank 3
        int bank1Value = classUnderTest.chrRead(0x0333);
        int bank2Value = classUnderTest.chrRead(0x1002);

        // Assert
        assertEquals(95, bank1Value);
        assertEquals(84, bank2Value);
    }

    @Test
    public void testPrgRam() {
        // Arrange
        createMapper(16 * BANK_16K, 32 * BANK_4K);

        // Act
        classUnderTest.prgWrite(0x6300, (byte) 25);
        int value = classUnderTest.prgRead(0x6300);

        // Assert
        assertEquals(25, value);
    }

    @Test
    public void testPrgRamDisable() {
        // Arrange
        createMapper(16 * BANK_16K, 32 * BANK_4K);

        // Act
        classUnderTest.prgWrite(0x6300, (byte) 25);

        writeRegister(0xE000, 0b1_0000);  // Disable
        int disabledReadValue = classUnderTest.prgRead(0x6300);
        classUnderTest.prgWrite(0x6300, (byte) 30);

        writeRegister(0xE000, 0b0_0000);  // Enable
        int disabledWriteValue = classUnderTest.prgRead(0x6300);

        // Assert
        assertEquals(0, disabledReadValue);
        assertEquals(25, disabledWriteValue);
    }

    @Test
    public void testNametableMirroring() {
        // Arrange
        createMapper(16 * BANK_16K, 32 * BANK_4K);
        ArgumentCaptor<SetMirroringEvent> argument = ArgumentCaptor.forClass(SetMirroringEvent.class);
        Consumer<com.jsb.nes.common.events.Event> callback = mock(Consumer.class);
        EventType.SET_MIRRORING.listen(Entity.TEST, callback);

        // Act
        writeRegister(0x8123, 0b0_0001);   // Mirror mode 1-screen, upper bank
        writeRegister(0x8123, 0b0_0010);   // Mirror mode vertical

        // Assert
        verify(callback, times(2)).accept(argument.capture());
        List<SetMirroringEvent> events = argument.getAllValues();
        assertEquals(2, events.size());
        assertInstanceOf(SetMirroringEvent.class, events.get(0));
        assertInstanceOf(SetMirroringEvent.class, events.get(1));
        assertEquals(NameTableMirror.SINGLE_UPPER_BANK, events.get(0).mirroring);
        assertEquals(NameTableMirror.VERTICAL, events.get(1).mirroring);
    }


    private void createMapper(int prgRamSize, int chrRamSize) {
        classUnderTest = new Mapper1_MMC1();
        prgRam = new byte[prgRamSize];
        chrRam = new byte[chrRamSize];
        classUnderTest.load(prgRam, chrRam);
    }

    private void writeRegister(int address, int value) {
        for (int i = 0; i < 5; i++) {
            classUnderTest.prgWrite(address, (byte) (value & 0x01));
            value >>= 1;
        }
    }
}
