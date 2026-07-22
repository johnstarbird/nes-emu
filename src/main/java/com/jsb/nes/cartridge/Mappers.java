package com.jsb.nes.cartridge;

import com.jsb.nes.cartridge.mapper.Mapper0_NROM;
import com.jsb.nes.cartridge.mapper.Mapper1_MMC1;
import com.jsb.nes.common.exception.MapperNotFoundException;

public class Mappers {

    public static final int NUM_MAPPERS = 256;  // For now; it actually can go higher
    private static final Mapper[] map = new Mapper[NUM_MAPPERS];

    static {
        map[0] = new Mapper0_NROM();
        map[1] = new Mapper1_MMC1();
    }

    static public Mapper getMapper(int mapperNum) {
        if (map[mapperNum] == null) {
            throw new MapperNotFoundException("Mapper %d not implemented".formatted(mapperNum));
        }

        return map[mapperNum];
    }
}
