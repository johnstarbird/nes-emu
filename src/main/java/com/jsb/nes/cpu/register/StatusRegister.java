package com.jsb.nes.cpu.register;

/**
 * Status register
 */
public class StatusRegister {
    // NOTES:
    // - Decimal flag normally causes adds and subtracts to use BCD.  However, it was
    //     disabled on the NES to avoid paying patent royalties.  You can still set, 
    //     clear, and query it all day long if you want to, though.
    // - Flag B indicates a software interrupt.
    // - Flag 1 is unused, and is always pushed to the stack set.
    public static final int FLAG_CARRY = 0b0000_0001;
    public static final int FLAG_ZERO = 0b0000_0010;
    public static final int FLAG_INTERRUPT_DISABLE = 0b0000_0100;
    public static final int FLAG_DECIMAL = 0b0000_1000;
    public static final int FLAG_B = 0b0001_0000;
    public static final int FLAG_1 = 0b0010_0000;
    public static final int FLAG_OVERFLOW = 0b0100_0000;
    public static final int FLAG_NEGATIVE = 0b1000_0000;
    public static final int FLAG_MASK = 0b1111_1111;

    private int value = 0;

    /**
     * Get the value of the flags register.  Only used for pushing onto the stack
     * on interrupt.
     * @return Flags register as an int.
     */
    public int get() {
        return value;
    }

    /**
     * Set the value of the flags register.  Only used when restoring from the stack
     * on return from interrupt.
     * @param value Value of the flags register.
     */
    public void set(int value) {
        // Clear the B flag because it doesn't actually exist in the status register.
        // It will always be read as false.
        this.value = value & ~FLAG_B;
    }

    /**
     * Set the carry flag to the given value.
     * @param flag Value to set the flag to.
     */
    public void setCarry(boolean flag) {
        if (flag) {
            value |= FLAG_CARRY;
        } else {
            value &= ~FLAG_CARRY & FLAG_MASK;
        }
    }

    /**
     * Get the carry flag.
     * @return True if the carry flag is set, else false.
     */
    public boolean isCarry() {
        return (value & FLAG_CARRY) != 0;
    }

    /**
     * Get the value of the carry flag.  Simplifies logic when you want to add or
     * subtract the carry flag from a sum.
     * @return Value of the carry flag, 1 or 0.
     */
    public int getCarry() {
        return value & FLAG_CARRY;      // Since carry is conveniently in the LSB
    }

    /**
     * Set the zero flag to the given value.
     * @param flag Value to set the flag to.
     */
    public void setZero(boolean flag) {
        if (flag) {
            value |= FLAG_ZERO;
        } else {
            value &= ~FLAG_ZERO & FLAG_MASK;
        }
    }

    /**
     * Get the zero flag.
     * @return True if the zero flag is set, else false.
     */
    public boolean isZero() {
        return (value & FLAG_ZERO) != 0;
    }

    /**
     * Set the interrupt disable flag to the given value.
     * @param flag Value to set the flag to.
     */
    public void setInterruptDisable(boolean flag) {
        if (flag) {
            value |= FLAG_INTERRUPT_DISABLE;
        } else {
            value &= ~FLAG_INTERRUPT_DISABLE & FLAG_MASK;
        }
    }

    /**
     * Get the interrupt disable flag.
     * @return True if the interrupt disable flag is set, else false.
     */
    public boolean isInterruptDisable() {
        return (value & FLAG_INTERRUPT_DISABLE) != 0;
    }

    /**
     * Set the decimal flag to the given value.
     * @param flag Value to set the flag to.
     */
    public void setDecimal(boolean flag) {
        if (flag) {
            value |= FLAG_DECIMAL;
        } else {
            value &= ~FLAG_DECIMAL & FLAG_MASK;
        }
    }

    /**
     * Get the decimal flag.
     * @return True if the decimal flag is set, else false.
     */
    public boolean isDecimal() {
        return (value & FLAG_DECIMAL) != 0;
    }

    /**
     * Get the software interrupt flag.
     * @return Always returns false.
     */
    public boolean isSwInterrupt() {
        return false;
    }

    /**
     * Set the overflow flag to the given value.
     * @param flag Value to set the flag to.
     */
    public void setOverflow(boolean flag) {
        if (flag) {
            value |= FLAG_OVERFLOW;
        } else {
            value &= ~FLAG_OVERFLOW & FLAG_MASK;
        }
    }

    /**
     * Get the overflow flag.
     * @return True if the overflow flag is set, else false.
     */
    public boolean isOverflow() {
        return (value & FLAG_OVERFLOW) != 0;
    }

    /**
     * Set the negative flag to the given value.
     * @param flag Value to set the flag to.
     */
    public void setNegative(boolean flag) {
        if (flag) {
            value |= FLAG_NEGATIVE;
        } else {
            value &= ~FLAG_NEGATIVE & FLAG_MASK;
        }
    }

    /**
     * Get the negative flag.
     * @return True if the negative flag is set, else false.
     */
    public boolean isNegative() {
        return (value & FLAG_NEGATIVE) != 0;
    }
}
