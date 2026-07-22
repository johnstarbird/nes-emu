package com.jsb.nes.cartridge.mapper.common;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Map an address from the addressable CHR or PRG RAM into the physical memory on the cartridge.
 * The addressable space is broken into banks, each of which is mapped to physical memory
 * according to one or more registers.  A visual of CHR RAM, for example, might look like:
 * <pre>
 *
 *             $0000   $0400   $0800   $0C00   $1000   $1400   $1800   $1C00
 *            +---------------+---------------+-------+-------+-------+-------+
 * CHR Mode:  |      {0}      |      R:0      |  R:1  |  R:2  |  R:3  |  R:4  |
 *            +---------------+---------------+---------------+---------------+
 *</pre>
 * In this example, the first range from $0000 to $07FF is a 2KiB block statically mapped to
 * the first bank of physical memory.  The second 2KiB block is mapped to a bank of memory
 * indicated by register R:0.  The rest of the registers map 1KiB blocks to their respective
 * banks.
 * <br><br>
 * Note that the wider banks will use a different scale than the smaller ones.  For example,
 * if your physical memory is 32KiB, there will be eight 1KiB banks but four 2KiB banks.
 * Therefore, the register value is typically shifted one bit to the right before being
 * used to do the mapping.
 * <br>
 * <br>
 * Further, each mapping has a baseline bank size which should remain the same for each
 * MemoryBankMapper defined.  For example, look at the real-world example of Mapper 1
 * PRG mapping:
 * <pre>
 *                $8000   $A000   $C000   $E000
 *              +-------------------------------+
 * Mode 1:      |              R:0              |
 *              +-------------------------------+
 * Mode 2:      |     { 0 }     |      R:0      |
 *              +---------------+---------------+
 * Mode 3:      |      R:0      |     { -1 }    |
 *              +---------------+---------------+
 * </pre>
 * There will be three instances of MemoryBankMapper, and the one used will depend on which
 * mode is being used.  The baseline bank size for all three modes is $4000 (16KiB), even
 * though mode 1 has a single bank of size $8000 (32KiB).  When the mapper is using mode 1,
 * the low bit of the register will be ignored, which is exactly what the mapper will expect.
 * <h3>Implementation</h3>
 * In this class we're using an array of mappings.  These will all be the same size, equal to
 * the baseline segment size.  Each member will have a segment mapper to describe how to map
 * any address that falls into that segment.  Using the first image above as an example, the
 * array would be of size 8:
 * <ul>
 *     <li>Indices 0 and 1 map the static segment $0000 - $07FF</li>
 *     <li>Indices 2 and 3 map the segment $0800 - $0FFF using register R:0</li>
 *     <li>Index 4 maps the segment $1000 - $13FF using register R:1</li>
 *     <li>Index 5 maps the segment $1400 - $17FF using register R:2</li>
 *     <li>Index 6 maps the segment $1800 - $1BFF using register R:3</li>
 *     <li>Index 7 maps the segment $1C00 - $1FFF using register R:4</li>
 * </ul>
 * The SegmentMapper does the actual mapping.  For the example here, there would be six segment
 * mappers allocated.  Indices 0 and 1 of the array would point to the same mapper, as would
 * indices 2 and 3.  To populate the segment mapper, we need to know the start address of its
 * segment, and the start address of physical memory that it's mapped to.  To map an address,
 * we can subtract the start address of the segment to get the offset within the segment, then
 * add the start address of the segment in physical memory.  For efficiency, though, we can
 * combine the two offsets into a single value and apply that to mapping requests.
 */
public class MemoryBankMapper {

    private final SegmentMapper[] mappers;
    private final Map<String, SegmentMapper> registerMap = new HashMap<>();
    private final int baselinePageSize;

    public MemoryBankMapper(int physicalMemorySize, int baselinePageSize, VirtualSegment[] segments) {
        this.baselinePageSize = baselinePageSize;

        // Figure out the parameters to create our SegmentMapper array
        int totalSegmentedMemorySize = Arrays.stream(segments).mapToInt(segment -> segment.size).sum();

        // Build up the mappers and set the array pointers to them.  The index keeps track of which
        // page we're adding in the segmented memory, since a larger segment may be composed of
        // multiple pages.
        int totalMapperSegments = totalSegmentedMemorySize / baselinePageSize;
        mappers = new SegmentMapper[totalMapperSegments];
        int index = 0;
        for (VirtualSegment segment : segments) {
            int segmentStartAddress = index * baselinePageSize;
            int numPages = segment.size / baselinePageSize;
            int offset = 0;
            if (segment.isFixed) {
                int physicalAddressStart = segment.fixedPosition * segment.size;
                if (physicalAddressStart < 0) {
                    // Counting backward from the end of memory
                    physicalAddressStart += physicalMemorySize;
                }
                offset = -segmentStartAddress + physicalAddressStart;
            }
            SegmentMapper mapper = new SegmentMapper(segment.size, segmentStartAddress, offset);
            for (int i = 0; i < numPages; i++) {
                mappers[index++] = mapper;
            }
            if (!segment.isFixed) {
                registerMap.put(segment.registerName, mapper);
            }
        }
    }

    /**
     * Update the mapper info with a new register value
     * @param registerName The register name given at creation time
     * @param value The new value for the register.  If low-order bits should be ignored, this
     *              method will take care of it.
     */
    public void updateRegister(String registerName, int value) {
        SegmentMapper mapper = registerMap.get(registerName);
        int numPagesInSegment = mapper.size / baselinePageSize;
        int physicalAddressStart = mapper.size * (value / numPagesInSegment);   // Effectively bit-shift value
        mapper.offset = -mapper.segmentStartAddress + physicalAddressStart;
    }

    /**
     * Translate an address from the mapped address range into physical memory
     * @param address Address in the CHR or PRG address space.  It is zero-based, so the caller
     *                must subtract the start address of the virtual memory range
     * @return The address within physical memory
     */
    public int mapAddress(int address) {
        int pageNum = address / baselinePageSize;   // Truncated to give page number
        return address + mappers[pageNum].offset;
    }

    /**
     * Internal representation of each segment.
     */
    private static class SegmentMapper {
        public int size;                 // In bytes
        public int segmentStartAddress;  // Within the segmented memory space; remains constant
        public int offset;               // Value to add to segmented memory address to get physical memory address

        public SegmentMapper(int size, int segmentStartAddress, int offset) {
            this.size = size;
            this.segmentStartAddress = segmentStartAddress;
            this.offset = offset;
        }
    }

    /**
     * Description of each virtual segment of memory that is mapped to physical memory
     */
    public static class VirtualSegment {
        final private int size;            // Size of the segment, in bytes.  Assumed to be a power of 2.
        final private boolean isFixed;     // Uses a fixed bank within physical memory
        final private int fixedPosition;   // Bank number in physical memory, if fixed.  A negative number means count from the end.
        final private String registerName;  // How the caller refers to the register when changing its value

        /**
         * Common constructor, hidden from the caller.  They should use either of the creation methods
         * to get an instance of the object
         * @param size Size of the virtual segment, in bytes
         * @param isFixed True if this is a fixed segment, false if dynamic
         * @param fixedPosition Position of the segment in physical memory, if fixed.  If dynamic, the
         *                      caller will set the value later in an update call.
         * @param registerName Name of the register for reference when updating.  Since fixed segments
         *                     will never be updated, there is no associated register for them.
         */
        private VirtualSegment(int size, boolean isFixed, int fixedPosition, String registerName) {
            this.size = size;
            this.isFixed = isFixed;
            this.fixedPosition = fixedPosition;
            this.registerName = registerName;
        }

        /**
         * Create a fixed segment in virtual memory
         * @param size Size of the segment in bytes
         * @param physicalBank Physical bank of memory that this segment points to.  The bank is based off
         *                     the given size of the virtual segment.  A value of 0 points to the beginning
         *                     of physical memory.  A negative value indicates a count from the end of
         *                     physical memory.
         * @return The virtual segment describing the fixed mapping.
         */
        public static VirtualSegment createFixedSegment(int size, int physicalBank) {
            return new VirtualSegment(size, true, physicalBank, "");
        }

        /**
         * Create a dynamically mapped segment from virtual memory.  The actual mapping is not defined
         * here, and must be set later with the {@link #updateRegister} method.
         * @param size Size of the segment in bytes
         * @param registerName Reference to the register that defines the mapping to physical memory.
         *                     This will be passed to the {@link #updateRegister} method.
         * @return The virtual segment describing the dynamic mapping.
         */
        public static VirtualSegment createDynamicSegment(int size, String registerName) {
            return new VirtualSegment(size, false, 0, registerName);
        }
    }
}
