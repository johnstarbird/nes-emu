package com.jsb.nes.ppu.register.internal;

import com.jsb.nes.ppu.DotScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class LoopyTest {

    @Mock
    private DotScheduler dotScheduler;

    @InjectMocks
    private Loopy classUnderTest;

    @Test
    public void testLoopyValueBasics() {
        // Arrange

        // Act
        classUnderTest.updateXScroll(0b01110_101);
        classUnderTest.updateYScroll(0b00011_010);
        classUnderTest.updateNametable(0b01);

        int beforeV = classUnderTest.getV();
        int beforeVAddr = classUnderTest.getVAsAddressOffset();
        int beforeFineX = classUnderTest.getFineX();
        int beforeNametable = classUnderTest.getNametable();
        classUnderTest.updateOnPpuaddrWrite2();
        int afterV = classUnderTest.getV();
        int afterVAddr = classUnderTest.getVAsAddressOffset();
        int afterFineX = classUnderTest.getFineX();
        int afterNametable = classUnderTest.getNametable();

        // Assert
        assertEquals(0, beforeV);
        assertEquals(0, beforeVAddr);
        assertEquals(0b101, beforeFineX);
        assertEquals(0, beforeNametable);
        assertEquals(0b010_01_00011_01110, afterV);
        assertEquals(0b000_01_00011_01110, afterVAddr);
        assertEquals(0b101, afterFineX);
        assertEquals(0b01, afterNametable);
    }

    @Test
    public void testLoopyIncrementXScroll() {
        // Arrange

        // Act
        classUnderTest.updateXScroll(0b00110_000);
        classUnderTest.updateNametable(0b01);
        classUnderTest.updateOnPpuaddrWrite2();
        int beforeAddr = classUnderTest.getVAsAddressOffset();
        classUnderTest.incrementXScroll();
        int afterAddr = classUnderTest.getVAsAddressOffset();

        // Assert
        assertEquals(0b000_01_00000_00110, beforeAddr);
        assertEquals(0b000_01_00000_00111, afterAddr);
    }

    @Test
    public void testLoopyIncrementXScrollWrapped() {
        // Arrange

        // Act
        classUnderTest.updateXScroll(0b11111_000);
        classUnderTest.updateNametable(0b11);
        classUnderTest.updateOnPpuaddrWrite2();
        int beforeAddr = classUnderTest.getVAsAddressOffset();
        classUnderTest.incrementXScroll();
        int afterAddr = classUnderTest.getVAsAddressOffset();

        // Assert
        assertEquals(0b000_11_00000_11111, beforeAddr);
        assertEquals(0b000_10_00000_00000, afterAddr);
    }

    @Test
    public void testLoopyIncrementYScroll() {
        // Arrange

        // Act
        classUnderTest.updateYScroll(0b01101_001);
        classUnderTest.updateNametable(0b01);
        classUnderTest.updateOnPpuaddrWrite2();
        int beforeV = classUnderTest.getV();
        classUnderTest.incrementYScroll();
        int afterV = classUnderTest.getV();

        // Assert
        assertEquals(0b001_01_01101_00000, beforeV);
        assertEquals(0b010_01_01101_00000, afterV);
    }

    @Test
    public void testLoopyIncrementYScrollWrapCoarse() {
        // Arrange

        // Act
        classUnderTest.updateYScroll(0b01101_111);
        classUnderTest.updateNametable(0b01);
        classUnderTest.updateOnPpuaddrWrite2();
        int beforeV = classUnderTest.getV();
        classUnderTest.incrementYScroll();
        int afterV = classUnderTest.getV();

        // Assert
        assertEquals(0b111_01_01101_00000, beforeV);
        assertEquals(0b000_01_01110_00000, afterV);
    }

    @Test
    public void testLoopyIncrementYScrollWrapNametable() {
        // Arrange

        // Act
        classUnderTest.updateYScroll(0b11101_111);
        classUnderTest.updateNametable(0b11);
        classUnderTest.updateOnPpuaddrWrite2();
        int beforeV = classUnderTest.getV();
        classUnderTest.incrementYScroll();
        int afterV = classUnderTest.getV();

        // Assert
        assertEquals(0b111_11_11101_00000, beforeV);
        assertEquals(0b000_01_00000_00000, afterV);
    }

    @Test
    public void testLoopyIncrementYScrollFrom30() {
        // Arrange

        // Act
        classUnderTest.updateYScroll(0b11110_111);
        classUnderTest.updateNametable(0b11);
        classUnderTest.updateOnPpuaddrWrite2();
        int beforeV = classUnderTest.getV();
        classUnderTest.incrementYScroll();
        int middleV = classUnderTest.getV();
        for (int i = 0; i < 8; i++) classUnderTest.incrementYScroll();
        int afterV = classUnderTest.getV();

        // Assert
        assertEquals(0b111_11_11110_00000, beforeV);
        assertEquals(0b000_11_11111_00000, middleV);
        assertEquals(0b000_11_00000_00000, afterV);
    }

    @Test
    public void testLoopyResetXScroll() {
        // Arrange

        // Act
        classUnderTest.updateXScroll(0b00110_010);
        classUnderTest.updateNametable(0b01);
        classUnderTest.updateOnPpuaddrWrite2();
        classUnderTest.updateXScroll(0b01000_010);
        classUnderTest.updateNametable(0b10);

        int beforeAddr = classUnderTest.getVAsAddressOffset();
        int beforeFineX = classUnderTest.getFineX();
        classUnderTest.resetXScroll();
        int afterAddr = classUnderTest.getVAsAddressOffset();
        int afterFineX = classUnderTest.getFineX();     // Should not change

        // Assert
        assertEquals(0b000_01_00000_00110, beforeAddr);
        assertEquals(0b010, beforeFineX);
        assertEquals(0b000_00_00000_01000, afterAddr);
        assertEquals(0b010, afterFineX);
    }

    @Test
    public void testLoopyResetYScroll() {
        // Arrange

        // Act
        classUnderTest.updateYScroll(0b01101_001);
        classUnderTest.updateNametable(0b01);
        classUnderTest.updateOnPpuaddrWrite2();
        classUnderTest.updateYScroll(0b01011_101);
        classUnderTest.updateNametable(0b10);
        int beforeV = classUnderTest.getV();
        classUnderTest.resetYScroll();
        int afterV = classUnderTest.getV();

        // Assert
        assertEquals(0b001_01_01101_00000, beforeV);
        assertEquals(0b101_11_01011_00000, afterV);
    }
}
