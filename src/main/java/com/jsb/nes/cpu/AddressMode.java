package com.jsb.nes.cpu;

import java.util.EnumSet;

/**
 * Address mode.  The Execution Type is more specific than the address mode.  This is just
 * here for debugging purposes; specifically for disassembly.
 */
public enum AddressMode {
    // Instruction target is the accumulator, needs no dereference formatting
    // Formatted as: OPC A
    ACCUMULATOR {
        @Override
        public String formatInstruction(ExecutionContext context) {
            context.dbgEffectiveAddress = 0;
            return "%02X        %3s A".formatted(
                    context.dbgOpcode, OpCode.get(context.dbgOpcode).instruction.name());
        }
    },

    // Instruction target is the address at the two bytes following the opcode.  Valid for
    // jump instructions, but dereference debugging not needed for those.
    // Formatted as: OPC $ADDR
    ABSOLUTE {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = (context.dbgPlus2 << 8) | context.dbgPlus1;
            context.dbgEffectiveAddress = address;

            String base = "%02X %02X %02X  %3s $%04X".formatted(
                    context.dbgOpcode, context.dbgPlus1, context.dbgPlus2,
                    OpCode.get(context.dbgOpcode).instruction.name(), address);

            switch (OpCode.get(context.dbgOpcode).executionType) {
                case ABSOLUTE_READ, ABSOLUTE_STORE, RMW_ABSOLUTE:
                    return "%s = %02X".formatted(base, context.byteUtil.toUInt(context.memory.read(address)));
                default:
                    return base;
            }
        }
    },

    // Instruction target is the address at the two bytes following the opcode, offset by
    // the X index register.  Always needs dereference.
    // Formatted as: OPC $ADDR,X
    ABSOLUTE_X {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = (context.dbgPlus2 << 8) | context.dbgPlus1 + context.dbgX;
            context.dbgEffectiveAddress = address;

            return "%02X %02X %02X  %3s $%04X = %02X".formatted(
                    context.dbgOpcode, context.dbgPlus1, context.dbgPlus2,
                    OpCode.get(context.dbgOpcode).instruction.name(),
                    context.dbgEffectiveAddress, context.byteUtil.toUInt(context.memory.read(address)));
        }
    },

    // Instruction target is the address at the two bytes following the opcode, offset by
    // the Y index register.  Always needs dereference.
    // Formatted as: OPC $ADDR,Y
    ABSOLUTE_Y {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = (context.dbgPlus2 << 8) | context.dbgPlus1 + context.dbgY;
            context.dbgEffectiveAddress = address;

            return "%02X %02X %02X  %3s $%04X = %02X".formatted(
                    context.dbgOpcode, context.dbgPlus1, context.dbgPlus2,
                    OpCode.get(context.dbgOpcode).instruction.name(),
                    context.dbgEffectiveAddress, context.byteUtil.toUInt(context.memory.read(address)));
        }
    },

    // Instruction target value immediately follows the opcode.  No dereference necessary.
    // Formatted as: OPC #$XX
    IMMEDIATE {
        @Override
        public String formatInstruction(ExecutionContext context) {
            context.dbgEffectiveAddress = 0;
            return "%02X %02X     %3s #$%2$02X".formatted(
                    context.dbgOpcode, context.dbgPlus1, OpCode.get(context.dbgOpcode).instruction.name());
        }
    },

    // Instruction has no target value
    // Formatted as: OPC
    IMPLIED {
        @Override
        public String formatInstruction(ExecutionContext context) {
            context.dbgEffectiveAddress = 0;
            return "%02X        %3s".formatted(
                    context.dbgOpcode, OpCode.get(context.dbgOpcode).instruction.name());
        }
    },

    // Jump instruction, target is at the two bytes that the address points to, with a caveat:
    // Due to a hardware bug, if the low byte of the indirect address is 0xFF, the following
    // byte will be read from the same page.
    // Formatted as: OPC ($ADDR)
    INDIRECT {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int baseAddress = (context.dbgPlus2 << 8) | context.dbgPlus1;
            int indirectHigh = context.byteUtil.toUInt(context.memory.read(baseAddress));
            baseAddress = context.dbgPlus1 == 0xFF ? baseAddress & 0xFF00 : baseAddress + 1;    // HW bug
            int indirectLow = context.byteUtil.toUInt(context.memory.read(baseAddress));
            int address = (indirectHigh << 8) | indirectLow;
            context.dbgEffectiveAddress = address;

            return "%02X %02X %02X  %3s = $%04X".formatted(
                    context.dbgOpcode, context.dbgPlus1, context.dbgPlus2,
                    OpCode.get(context.dbgOpcode).instruction.name(), address);
        }
    },

    // Add X register to Zero-page address, use as indirect address
    // Formatted as: OPC ($ZZ,X)
    INDIRECT_X {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int baseAddr = (context.dbgPlus1 + context.dbgX) & 0xFF;
            int address = context.byteUtil.toUInt(context.memory.read(baseAddr)) << 8
                    | context.byteUtil.toUInt(context.memory.read((baseAddr + 1) & 0xFF));
            context.dbgEffectiveAddress = address;
            return "%02X %02X    %3s ($%02X,X) @ %02X = %04X = %02X".formatted(
                    context.dbgOpcode, context.dbgPlus1,
                    OpCode.get(context.dbgOpcode).instruction.name(), context.dbgPlus1,
                    baseAddr, address, context.byteUtil.toUInt(context.memory.read(address)));
        }
    },

    // Use Zero-page address as indirect address, then add Y register to get effective address.
    // Formatted as: OPC ($ZZ),Y
    INDIRECT_Y {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = context.byteUtil.toUInt(context.memory.read(context.dbgPlus1)) << 8
                    | context.byteUtil.toUInt(context.memory.read((context.dbgPlus1 + 1) & 0xFF));
            int effectiveAddress = address + context.dbgY;
            context.dbgEffectiveAddress = effectiveAddress;
            return "%02X %02X    %3s ($%02X),Y = $%04X @ $%04X = %02X".formatted(
                    context.dbgOpcode, context.dbgPlus1,
                    OpCode.get(context.dbgOpcode).instruction.name(), context.dbgPlus1,
                    address, effectiveAddress, context.byteUtil.toUInt(context.memory.read(effectiveAddress)));
        }
    },

    // Jump to address at PC (after instruction) plus operand as signed byte.
    // Formatted as: OPC $BB
    // Displayed as: OPC $ADDR
    RELATIVE {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = context.dbgPc + ((byte) context.dbgPlus1);
            context.dbgEffectiveAddress = address;
            return "%02X %02X    %3s $%04X".formatted(
                    context.dbgOpcode, context.dbgPlus1,
                    OpCode.get(context.dbgOpcode).instruction.name(), address);
        }
    },

    // Zero-page address
    // Formatted as: OPC $ZZ
    ZERO_PAGE {
        @Override
        public String formatInstruction(ExecutionContext context) {
            context.dbgEffectiveAddress = context.dbgPlus1;
            return "%02X %02X    %3s $%02X = %02x".formatted(
                    context.dbgOpcode, context.dbgPlus1,
                    OpCode.get(context.dbgOpcode).instruction.name(), context.dbgPlus1,
                    context.byteUtil.toUInt(context.memory.read(context.dbgPlus1)));
        }
    },

    // Zero-page address, indexed by X register
    // Formatted as: OPC $ZZ,X
    ZERO_PAGE_X {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = (context.dbgPlus1 + context.dbgX) & 0xFF;
            context.dbgEffectiveAddress = address;
            return "%02X %02X    %3s $%02X,X @ %02X = %02x".formatted(
                    context.dbgOpcode, context.dbgPlus1,
                    OpCode.get(context.dbgOpcode).instruction.name(), context.dbgPlus1, address,
                    context.byteUtil.toUInt(context.memory.read(address)));
        }
    },

    // Zero-page address, indexed by Y register
    // Formatted as: OPC $ZZ,Y
    ZERO_PAGE_Y {
        @Override
        public String formatInstruction(ExecutionContext context) {
            int address = (context.dbgPlus1 + context.dbgY) & 0xFF;
            context.dbgEffectiveAddress = address;
            return "%02X %02X    %3s $%02X,Y @ %02X = %02x".formatted(
                    context.dbgOpcode, context.dbgPlus1,
                    OpCode.get(context.dbgOpcode).instruction.name(), context.dbgPlus1, address,
                    context.byteUtil.toUInt(context.memory.read(address)));
        }
    },

    ;

    public abstract String formatInstruction(ExecutionContext context);
}
