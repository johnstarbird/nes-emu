package com.jsb.nes.common;

/**
 * 8-bit register
 */
public class BitfieldRegister8<E extends Enum<E>> extends Register8 {

    protected final BitFields<E> bitFields;

    public BitfieldRegister8(Class<E> clazz) {
        super();
        bitFields = new BitFields<>(clazz);
    }

    public int getField(E field) {
        return bitFields.fromField(field, get());
    }

    public boolean isField(E field) {
        return bitFields.flagFromField(field, get());
    }

    public void setField(E field, int value) {
        set(bitFields.setField(field, super.get(), value));
    }

    public void setField(E field, boolean value) {
        set(bitFields.setField(field, super.get(), value));
    }
}
