package com.jsb.nes.controller;

import com.jsb.nes.hardware.controller.HwController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ControllerTest {

    @Mock
    private HwController hwController;

    @InjectMocks
    private Controller classUnderTest;

    @Test
    public void testBasicReadCycle() {
        // Arrange
        when(hwController.isPressed(ControllerButton.A)).thenReturn(true);
        when(hwController.isPressed(ControllerButton.B)).thenReturn(false);
        when(hwController.isPressed(ControllerButton.SELECT)).thenReturn(true);
        when(hwController.isPressed(ControllerButton.START)).thenReturn(false);
        when(hwController.isPressed(ControllerButton.UP)).thenReturn(false);
        when(hwController.isPressed(ControllerButton.DOWN)).thenReturn(false);
        when(hwController.isPressed(ControllerButton.LEFT)).thenReturn(true);
        when(hwController.isPressed(ControllerButton.RIGHT)).thenReturn(false);

        // Act
        boolean read1 = classUnderTest.isCurrentButtonPressed();
        boolean read2 = classUnderTest.isCurrentButtonPressed();
        boolean read3 = classUnderTest.isCurrentButtonPressed();
        boolean read4 = classUnderTest.isCurrentButtonPressed();
        boolean read5 = classUnderTest.isCurrentButtonPressed();
        boolean read6 = classUnderTest.isCurrentButtonPressed();
        boolean read7 = classUnderTest.isCurrentButtonPressed();
        boolean read8 = classUnderTest.isCurrentButtonPressed();
        boolean read9 = classUnderTest.isCurrentButtonPressed();
        boolean read10 = classUnderTest.isCurrentButtonPressed();

        // Assert
        assertTrue(read1);
        assertFalse(read2);
        assertTrue(read3);
        assertFalse(read4);
        assertFalse(read5);
        assertFalse(read6);
        assertTrue(read7);
        assertFalse(read8);
        assertTrue(read9);
        assertTrue(read10);

        InOrder inOrder = inOrder(hwController);
        inOrder.verify(hwController).isPressed(ControllerButton.A);
        inOrder.verify(hwController).isPressed(ControllerButton.B);
        inOrder.verify(hwController).isPressed(ControllerButton.SELECT);
        inOrder.verify(hwController).isPressed(ControllerButton.START);
        inOrder.verify(hwController).isPressed(ControllerButton.UP);
        inOrder.verify(hwController).isPressed(ControllerButton.DOWN);
        inOrder.verify(hwController).isPressed(ControllerButton.LEFT);
        inOrder.verify(hwController).isPressed(ControllerButton.RIGHT);
        verify(hwController, never()).isPressed(ControllerButton.END_OF_BUTTON_LIST);
        verifyNoMoreInteractions(hwController);
    }

    @Test
    public void testStrobing() {
        // Arrange

        // Act
        classUnderTest.setStrobe(true);
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();

        // Assert
        verify(hwController, times(3)).isPressed(ControllerButton.A);
    }

    @Test
    public void testStrobeReset() {
        // Arrange

        // Act
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.setStrobe(true);
        classUnderTest.setStrobe(false);
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();

        // Assert
        InOrder inOrder = inOrder(hwController);
        inOrder.verify(hwController).isPressed(ControllerButton.A);
        inOrder.verify(hwController).isPressed(ControllerButton.B);
        inOrder.verify(hwController).isPressed(ControllerButton.SELECT);
        inOrder.verify(hwController).isPressed(ControllerButton.A);
        inOrder.verify(hwController).isPressed(ControllerButton.B);
        inOrder.verify(hwController).isPressed(ControllerButton.SELECT);
    }

    @Test
    public void testStrobeNoReset() {
        // Arrange

        // Act
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.setStrobe(false);
        classUnderTest.isCurrentButtonPressed();
        classUnderTest.isCurrentButtonPressed();

        // Assert
        InOrder inOrder = inOrder(hwController);
        inOrder.verify(hwController).isPressed(ControllerButton.A);
        inOrder.verify(hwController).isPressed(ControllerButton.B);
        inOrder.verify(hwController).isPressed(ControllerButton.SELECT);
        inOrder.verify(hwController).isPressed(ControllerButton.START);
    }
}
