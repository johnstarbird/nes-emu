package com.jsb.nes.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ControllersTest {

    @Mock
    private Controller controller1, controller2;

    private Controllers classUnderTest;

    @BeforeEach
    public void setup() {
        // Create the Controllers class manually, just to keep Mockito from getting confused
        classUnderTest = new Controllers(controller1, controller2);
    }

    @Test
    public void testGetters() {
        // Arrange

        // Act
        Controller c1 = classUnderTest.getController1();
        Controller c2 = classUnderTest.getController2();

        // Assert
        assertSame(controller1, c1);
        assertSame(controller2, c2);
    }

    @Test
    public void testSetStrobe() {
        // Arrange

        // Act
        classUnderTest.setStrobe((byte) 11);

        // Assert
        verify(controller1).setStrobe(true);
        verify(controller2).setStrobe(true);
    }

    @Test
    public void testClearStrobe() {
        // Arrange

        // Act
        classUnderTest.setStrobe((byte) 30);

        // Assert
        verify(controller1).setStrobe(false);
        verify(controller2).setStrobe(false);
    }

}
