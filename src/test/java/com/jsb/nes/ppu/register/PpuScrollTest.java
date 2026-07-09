package com.jsb.nes.ppu.register;

import com.jsb.nes.ppu.register.internal.Loopy;
import com.jsb.nes.ppu.register.internal.RegisterLatch;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PpuScrollTest {

    @Mock
    private RegisterLatch registerLatch;

    @Mock
    private Loopy loopyRegister;

    @InjectMocks
    private PpuScroll classUnderTest;

    @Test
    public void testBasics() {
        // Arrange
        when(registerLatch.isSecondWrite()).thenReturn(false, false, true);

        // Act
        classUnderTest.set(101);
        int x1 = classUnderTest.getXScroll();
        int y1 = classUnderTest.getYScroll();
        classUnderTest.set(102);
        int x2 = classUnderTest.getXScroll();
        int y2 = classUnderTest.getYScroll();
        classUnderTest.set(103);
        int x3 = classUnderTest.getXScroll();
        int y3 = classUnderTest.getYScroll();

        // Assert
        assertEquals(101, x1);
        assertEquals(0, y1);
        assertEquals(102, x2);
        assertEquals(0, y2);
        assertEquals(102, x3);
        assertEquals(103, y3);
    }
}
