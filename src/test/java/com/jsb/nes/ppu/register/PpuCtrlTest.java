package com.jsb.nes.ppu.register;

import com.jsb.nes.ppu.register.internal.AddressIncrementControl;
import com.jsb.nes.ppu.register.internal.Loopy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class PpuCtrlTest {

    @Mock
    private AddressIncrementControl addressIncrementControl;

    @Mock
    private Loopy loopyRegister;

    @InjectMocks
    private PpuCtrl classUnderTest;

    @Test
    public void testSetIncrementControl() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_0100);
        int value1 = classUnderTest.get();
        classUnderTest.set(0b0000_0000);
        int value2 = classUnderTest.get();

        // Assert
        InOrder inOrder = inOrder(addressIncrementControl);
        assertEquals(0b0000_0100, value1);
        inOrder.verify(addressIncrementControl).setIncrement(1);
        assertEquals(0b0000_0000, value2);
        inOrder.verify(addressIncrementControl).setIncrement(0);
    }

    @Test
    public void testGetBaseNametableId() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_0011);
        int value = classUnderTest.getBaseNametableId();

        // Assert
        assertEquals(3, value);
    }

    @Test
    public void testGetVramAddressIncrement1() {
        // Arrange

        // Act
        classUnderTest.set(0b0000_0100);
        int value = classUnderTest.getVramAddressIncrement();

        // Assert
        verify(addressIncrementControl).setIncrement(1);
        assertEquals(1, value);
    }

    @Test
    public void testGetVramAddressIncrement0() {
        // Arrange

        // Act
        classUnderTest.set(0b1111_1011);
        int value = classUnderTest.getVramAddressIncrement();

        // Assert
        verify(addressIncrementControl).setIncrement(0);
        assertEquals(0, value);
    }

    @Test
    public void testGetSpritePatternTableId() {
        // Arrange

        // Assert
        classUnderTest.set(0b0000_1000);
        int value = classUnderTest.getSpritePatternTableId();

        // Assert
        assertEquals(1, value);
    }

    @Test
    public void testGetBackgroundPatternTableId() {
        // Arrange

        // Assert
        classUnderTest.set(0b0001_0000);
        int value = classUnderTest.getBackgroundPatternTableId();

        // Assert
        assertEquals(1, value);
    }

    @Test
    public void testGetSpriteSizeId() {
        // Arrange

        // Assert
        classUnderTest.set(0b0010_0000);
        int value = classUnderTest.getSpriteSize();

        // Assert
        assertEquals(1, value);
    }

    @Test
    public void testGetMasterSlaveSelect() {
        // Arrange

        // Assert
        classUnderTest.set(0b0100_0000);    // Boom!
        int value = classUnderTest.getMasterSlaveSelect();

        // Assert
        assertEquals(0, value);     // Always reads as zero
    }

    @Test
    public void testIsVBlankNmiEnable() {
        // Arrange

        // Assert
        classUnderTest.set(0b1000_0000);
        boolean value = classUnderTest.isVBlankNmiEnabled();

        // Assert
        assertTrue(value);
    }

}
