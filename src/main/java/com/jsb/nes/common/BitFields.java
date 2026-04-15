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

    public int fromField(E field, int input) {
        BitFieldDef bitFieldDef = fieldMap.get(field);
        return (input >> bitFieldDef.offset) & bitFieldDef.mask;
    }

    public boolean flagFromField(E field, int input) {
        return fromField(field, input) != 0;
    }

    private static class BitFieldDef {
        public int offset;
        public int mask;

        BitFieldDef(int offset, int size) {
            this.offset = offset;
            this.mask = (1 << size) - 1;
        }
    }

    @Target(FIELD)
    @Retention(RUNTIME)
    public @interface BitField {
        int size() default 1;
        int offset();
    }
}
