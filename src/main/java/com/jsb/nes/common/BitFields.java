package com.jsb.nes.common;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.EnumMap;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

public class BitFields<E extends Enum<E>> {

    private final EnumMap<E, BitFieldDef> fieldMap;

    public BitFields(Class<E> clazz) {
        fieldMap = new EnumMap<>(clazz);
        for (E enumElement: clazz.getEnumConstants()) {
            try {
                Field enumField = enumElement.getClass().getField(enumElement.name());
                if (!enumField.isEnumConstant()) {
                    continue;
                }
                BitField bitField = enumField.getAnnotation(BitField.class);
                if (bitField != null) {
                    fieldMap.put(enumElement, new BitFieldDef(bitField.offset(), bitField.size()));
                }
            } catch (NoSuchFieldException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Get the value of the specified field from the given input.
     * @param field The enum ID of the desired field.
     * @param input The value to extract the field from.
     * @return The value contained in the field.
     */
    public int fromField(E field, int input) {
        BitFieldDef bitFieldDef = fieldMap.get(field);
        return (input & bitFieldDef.mask) >> bitFieldDef.offset ;
    }

    /**
     * Get the boolean value of the specified bit flag from the given input.  This method does
     * not check that the requested field is actually one bit wide, so use caution.
     * @param field The enum ID of the desired field.
     * @param input The BitField to extract the field from.
     * @return The bit value contained in the field.
     */
    public boolean flagFromField(E field, int input) {
        return fromField(field, input) != 0;
    }

    /**
     * Set the value of the field within the input value and return it.
     * @param field The enum ID of the desired field.
     * @param input The BitField in which to set the field.
     * @param value The value to set the field to.
     * @return The given input, with the specified bit field set to the specified value.
     */
    public int setField(E field, int input, int value) {
        BitFieldDef fieldDef = fieldMap.get(field);
        return (input & ~fieldDef.mask) | value << fieldDef.offset;
    }

    /**
     * Convenience method to set a boolean flag value within a bit field.
     * @param field The enum ID of the desired field.
     * @param input The BitField in which to set the field.
     * @param value The boolean value to set the field to.
     * @return The given input, with the specified bit field set to the specified value.
     */
    public int setField(E field, int input, boolean value) {
        return setField(field, input, value ? 1 : 0);
    }

    private static class BitFieldDef {
        public int offset;
        public int mask;

        BitFieldDef(int offset, int size) {
            this.offset = offset;
            this.mask = ((1 << size) - 1) << offset;
        }
    }

    @Target(FIELD)
    @Retention(RUNTIME)
    public @interface BitField {
        int size() default 1;
        int offset();
    }
}
