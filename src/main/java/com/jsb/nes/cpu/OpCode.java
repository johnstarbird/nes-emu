package com.jsb.nes.cpu;

public class OpCode {
    private static final OpCode[] opcodes = new OpCode[256];

    public final Instruction instruction;
    public final ExecutionType executionType;

    private OpCode(Instruction instruction, ExecutionType executionType) {
        this.instruction = instruction;
        this.executionType = executionType;
    }

    public static OpCode get(int codePoint) {
        return opcodes[codePoint];
    }

    static {
        opcodes[0x69] = new OpCode(Instruction.ADC, ExecutionType.IMMEDIATE);
        opcodes[0x65] = new OpCode(Instruction.ADC, ExecutionType.ZERO_PAGE_READ);
        opcodes[0x75] = new OpCode(Instruction.ADC, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0x6D] = new OpCode(Instruction.ADC, ExecutionType.ABSOLUTE_READ);
        opcodes[0x7D] = new OpCode(Instruction.ADC, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0x79] = new OpCode(Instruction.ADC, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0x61] = new OpCode(Instruction.ADC, ExecutionType.INDIRECT_X_READ);
        opcodes[0x71] = new OpCode(Instruction.ADC, ExecutionType.INDIRECT_Y_READ);

        opcodes[0x29] = new OpCode(Instruction.AND, ExecutionType.IMMEDIATE);
        opcodes[0x25] = new OpCode(Instruction.AND, ExecutionType.ZERO_PAGE_READ);
        opcodes[0x35] = new OpCode(Instruction.AND, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0x2D] = new OpCode(Instruction.AND, ExecutionType.ABSOLUTE_READ);
        opcodes[0x3D] = new OpCode(Instruction.AND, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0x39] = new OpCode(Instruction.AND, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0x21] = new OpCode(Instruction.AND, ExecutionType.INDIRECT_X_READ);
        opcodes[0x31] = new OpCode(Instruction.AND, ExecutionType.INDIRECT_Y_READ);

        opcodes[0x0A] = new OpCode(Instruction.ASL, ExecutionType.ACCUMULATOR);
        opcodes[0x06] = new OpCode(Instruction.ASL, ExecutionType.RMW_ZERO_PAGE);
        opcodes[0x16] = new OpCode(Instruction.ASL, ExecutionType.RMW_ZERO_PAGE_X);
        opcodes[0x0E] = new OpCode(Instruction.ASL, ExecutionType.RMW_ABSOLUTE);
        opcodes[0x1E] = new OpCode(Instruction.ASL, ExecutionType.RMW_ABSOLUTE_X);

        opcodes[0x90] = new OpCode(Instruction.BCC, ExecutionType.BRANCH);

        opcodes[0xB0] = new OpCode(Instruction.BCS, ExecutionType.BRANCH);

        opcodes[0xF0] = new OpCode(Instruction.BEQ, ExecutionType.BRANCH);

        opcodes[0x24] = new OpCode(Instruction.BIT, ExecutionType.ZERO_PAGE_READ);
        opcodes[0x2C] = new OpCode(Instruction.BIT, ExecutionType.ABSOLUTE_READ);

        opcodes[0x30] = new OpCode(Instruction.BMI, ExecutionType.BRANCH);

        opcodes[0xD0] = new OpCode(Instruction.BNE, ExecutionType.BRANCH);

        opcodes[0x10] = new OpCode(Instruction.BPL, ExecutionType.BRANCH);

        opcodes[0x00] = new OpCode(Instruction.BRK, ExecutionType.INTERRUPT);

        opcodes[0x50] = new OpCode(Instruction.BVC, ExecutionType.BRANCH);

        opcodes[0x70] = new OpCode(Instruction.BVS, ExecutionType.BRANCH);

        opcodes[0x18] = new OpCode(Instruction.CLC, ExecutionType.SINGLE_BYTE);

        opcodes[0xD8] = new OpCode(Instruction.CLD, ExecutionType.SINGLE_BYTE);

        opcodes[0x58] = new OpCode(Instruction.CLI, ExecutionType.SINGLE_BYTE);

        opcodes[0xB8] = new OpCode(Instruction.CLV, ExecutionType.SINGLE_BYTE);

        opcodes[0xC9] = new OpCode(Instruction.CMP, ExecutionType.IMMEDIATE);
        opcodes[0xC5] = new OpCode(Instruction.CMP, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xD5] = new OpCode(Instruction.CMP, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0xCD] = new OpCode(Instruction.CMP, ExecutionType.ABSOLUTE_READ);
        opcodes[0xDD] = new OpCode(Instruction.CMP, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0xD9] = new OpCode(Instruction.CMP, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0xC1] = new OpCode(Instruction.CMP, ExecutionType.INDIRECT_X_READ);
        opcodes[0xD1] = new OpCode(Instruction.CMP, ExecutionType.INDIRECT_Y_READ);

        opcodes[0xE0] = new OpCode(Instruction.CPX, ExecutionType.IMMEDIATE);
        opcodes[0xE4] = new OpCode(Instruction.CPX, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xEC] = new OpCode(Instruction.CPX, ExecutionType.ABSOLUTE_READ);

        opcodes[0xC0] = new OpCode(Instruction.CPY, ExecutionType.IMMEDIATE);
        opcodes[0xC4] = new OpCode(Instruction.CPY, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xCC] = new OpCode(Instruction.CPY, ExecutionType.ABSOLUTE_READ);

        opcodes[0xC6] = new OpCode(Instruction.DEC, ExecutionType.RMW_ZERO_PAGE);
        opcodes[0xD6] = new OpCode(Instruction.DEC, ExecutionType.RMW_ZERO_PAGE_X);
        opcodes[0xCE] = new OpCode(Instruction.DEC, ExecutionType.RMW_ABSOLUTE);
        opcodes[0xDE] = new OpCode(Instruction.DEC, ExecutionType.RMW_ABSOLUTE_X);

        opcodes[0xCA] = new OpCode(Instruction.DEX, ExecutionType.SINGLE_BYTE);

        opcodes[0x88] = new OpCode(Instruction.DEY, ExecutionType.SINGLE_BYTE);

        opcodes[0x49] = new OpCode(Instruction.EOR, ExecutionType.IMMEDIATE);
        opcodes[0x45] = new OpCode(Instruction.EOR, ExecutionType.ZERO_PAGE_READ);
        opcodes[0x55] = new OpCode(Instruction.EOR, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0x4D] = new OpCode(Instruction.EOR, ExecutionType.ABSOLUTE_READ);
        opcodes[0x5D] = new OpCode(Instruction.EOR, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0x59] = new OpCode(Instruction.EOR, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0x41] = new OpCode(Instruction.EOR, ExecutionType.INDIRECT_X_READ);
        opcodes[0x51] = new OpCode(Instruction.EOR, ExecutionType.INDIRECT_Y_READ);

        opcodes[0xE6] = new OpCode(Instruction.INC, ExecutionType.RMW_ZERO_PAGE);
        opcodes[0xF6] = new OpCode(Instruction.INC, ExecutionType.RMW_ZERO_PAGE_X);
        opcodes[0xEE] = new OpCode(Instruction.INC, ExecutionType.RMW_ABSOLUTE);
        opcodes[0xFE] = new OpCode(Instruction.INC, ExecutionType.RMW_ABSOLUTE_X);

        opcodes[0xE8] = new OpCode(Instruction.INX, ExecutionType.SINGLE_BYTE);

        opcodes[0xC8] = new OpCode(Instruction.INY, ExecutionType.SINGLE_BYTE);

        opcodes[0x4C] = new OpCode(Instruction.JMP, ExecutionType.JMP_ABSOLUTE);
        opcodes[0x6C] = new OpCode(Instruction.JMP, ExecutionType.JMP_INDIRECT);

        opcodes[0x20] = new OpCode(Instruction.JSR, ExecutionType.JMP_SUBROUTINE);

        opcodes[0xA9] = new OpCode(Instruction.LDA, ExecutionType.IMMEDIATE);
        opcodes[0xA5] = new OpCode(Instruction.LDA, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xB5] = new OpCode(Instruction.LDA, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0xAD] = new OpCode(Instruction.LDA, ExecutionType.ABSOLUTE_READ);
        opcodes[0xBD] = new OpCode(Instruction.LDA, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0xB9] = new OpCode(Instruction.LDA, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0xA1] = new OpCode(Instruction.LDA, ExecutionType.INDIRECT_X_READ);
        opcodes[0xB1] = new OpCode(Instruction.LDA, ExecutionType.INDIRECT_Y_READ);

        opcodes[0xA2] = new OpCode(Instruction.LDX, ExecutionType.IMMEDIATE);
        opcodes[0xA6] = new OpCode(Instruction.LDX, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xB6] = new OpCode(Instruction.LDX, ExecutionType.ZERO_PAGE_Y_READ);
        opcodes[0xAE] = new OpCode(Instruction.LDX, ExecutionType.ABSOLUTE_READ);
        opcodes[0xBE] = new OpCode(Instruction.LDX, ExecutionType.ABSOLUTE_Y_READ);

        opcodes[0xA0] = new OpCode(Instruction.LDY, ExecutionType.IMMEDIATE);
        opcodes[0xA4] = new OpCode(Instruction.LDY, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xB4] = new OpCode(Instruction.LDY, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0xAC] = new OpCode(Instruction.LDY, ExecutionType.ABSOLUTE_READ);
        opcodes[0xBC] = new OpCode(Instruction.LDY, ExecutionType.ABSOLUTE_X_READ);

        opcodes[0x4A] = new OpCode(Instruction.LSR, ExecutionType.ACCUMULATOR);
        opcodes[0x46] = new OpCode(Instruction.LSR, ExecutionType.RMW_ZERO_PAGE);
        opcodes[0x56] = new OpCode(Instruction.LSR, ExecutionType.RMW_ZERO_PAGE_X);
        opcodes[0x4E] = new OpCode(Instruction.LSR, ExecutionType.RMW_ABSOLUTE);
        opcodes[0x5E] = new OpCode(Instruction.LSR, ExecutionType.RMW_ABSOLUTE_X);

        opcodes[0xEA] = new OpCode(Instruction.NOP, ExecutionType.SINGLE_BYTE);

        opcodes[0x09] = new OpCode(Instruction.ORA, ExecutionType.IMMEDIATE);
        opcodes[0x05] = new OpCode(Instruction.ORA, ExecutionType.ZERO_PAGE_READ);
        opcodes[0x15] = new OpCode(Instruction.ORA, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0x0D] = new OpCode(Instruction.ORA, ExecutionType.ABSOLUTE_READ);
        opcodes[0x1D] = new OpCode(Instruction.ORA, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0x19] = new OpCode(Instruction.ORA, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0x01] = new OpCode(Instruction.ORA, ExecutionType.INDIRECT_X_READ);
        opcodes[0x11] = new OpCode(Instruction.ORA, ExecutionType.INDIRECT_Y_READ);

        opcodes[0x48] = new OpCode(Instruction.PHA, ExecutionType.PUSH);

        opcodes[0x08] = new OpCode(Instruction.PHP, ExecutionType.PUSH);

        opcodes[0x68] = new OpCode(Instruction.PLA, ExecutionType.PULL);

        opcodes[0x28] = new OpCode(Instruction.PLP, ExecutionType.PULL);

        opcodes[0x2A] = new OpCode(Instruction.ROL, ExecutionType.ACCUMULATOR);
        opcodes[0x26] = new OpCode(Instruction.ROL, ExecutionType.RMW_ZERO_PAGE);
        opcodes[0x36] = new OpCode(Instruction.ROL, ExecutionType.RMW_ZERO_PAGE_X);
        opcodes[0x2E] = new OpCode(Instruction.ROL, ExecutionType.RMW_ABSOLUTE);
        opcodes[0x3E] = new OpCode(Instruction.ROL, ExecutionType.RMW_ABSOLUTE_X);

        opcodes[0x6A] = new OpCode(Instruction.ROR, ExecutionType.ACCUMULATOR);
        opcodes[0x66] = new OpCode(Instruction.ROR, ExecutionType.RMW_ZERO_PAGE);
        opcodes[0x76] = new OpCode(Instruction.ROR, ExecutionType.RMW_ZERO_PAGE_X);
        opcodes[0x6E] = new OpCode(Instruction.ROR, ExecutionType.RMW_ABSOLUTE);
        opcodes[0x7E] = new OpCode(Instruction.ROR, ExecutionType.RMW_ABSOLUTE_X);

        opcodes[0x40] = new OpCode(Instruction.RTI, ExecutionType.INTERRUPT_RETURN);

        opcodes[0x60] = new OpCode(Instruction.RTS, ExecutionType.RETURN_SUBROUTINE);

        opcodes[0xE9] = new OpCode(Instruction.SBC, ExecutionType.IMMEDIATE);
        opcodes[0xE5] = new OpCode(Instruction.SBC, ExecutionType.ZERO_PAGE_READ);
        opcodes[0xF5] = new OpCode(Instruction.SBC, ExecutionType.ZERO_PAGE_X_READ);
        opcodes[0xED] = new OpCode(Instruction.SBC, ExecutionType.ABSOLUTE_READ);
        opcodes[0xFD] = new OpCode(Instruction.SBC, ExecutionType.ABSOLUTE_X_READ);
        opcodes[0xF9] = new OpCode(Instruction.SBC, ExecutionType.ABSOLUTE_Y_READ);
        opcodes[0xE1] = new OpCode(Instruction.SBC, ExecutionType.INDIRECT_X_READ);
        opcodes[0xF1] = new OpCode(Instruction.SBC, ExecutionType.INDIRECT_Y_READ);

        opcodes[0x38] = new OpCode(Instruction.SEC, ExecutionType.SINGLE_BYTE);

        opcodes[0xF8] = new OpCode(Instruction.SED, ExecutionType.SINGLE_BYTE);

        opcodes[0x78] = new OpCode(Instruction.SEI, ExecutionType.SINGLE_BYTE);

        opcodes[0x85] = new OpCode(Instruction.STA, ExecutionType.ZERO_PAGE_STORE);
        opcodes[0x95] = new OpCode(Instruction.STA, ExecutionType.ZERO_PAGE_X_STORE);
        opcodes[0x8D] = new OpCode(Instruction.STA, ExecutionType.ABSOLUTE_STORE);
        opcodes[0x9D] = new OpCode(Instruction.STA, ExecutionType.ABSOLUTE_X_STORE);
        opcodes[0x99] = new OpCode(Instruction.STA, ExecutionType.ABSOLUTE_Y_STORE);
        opcodes[0x81] = new OpCode(Instruction.STA, ExecutionType.INDIRECT_X_STORE);
        opcodes[0x91] = new OpCode(Instruction.STA, ExecutionType.INDIRECT_Y_STORE);

        opcodes[0x86] = new OpCode(Instruction.STX, ExecutionType.ZERO_PAGE_STORE);
        opcodes[0x96] = new OpCode(Instruction.STX, ExecutionType.ZERO_PAGE_Y_STORE);
        opcodes[0x8E] = new OpCode(Instruction.STX, ExecutionType.ABSOLUTE_STORE);

        opcodes[0x84] = new OpCode(Instruction.STY, ExecutionType.ZERO_PAGE_STORE);
        opcodes[0x94] = new OpCode(Instruction.STY, ExecutionType.ZERO_PAGE_X_STORE);
        opcodes[0x8C] = new OpCode(Instruction.STY, ExecutionType.ABSOLUTE_STORE);

        opcodes[0xAA] = new OpCode(Instruction.TAX, ExecutionType.SINGLE_BYTE);

        opcodes[0xA8] = new OpCode(Instruction.TAY, ExecutionType.SINGLE_BYTE);

        opcodes[0xBA] = new OpCode(Instruction.TSX, ExecutionType.SINGLE_BYTE);

        opcodes[0x8A] = new OpCode(Instruction.TXA, ExecutionType.SINGLE_BYTE);

        opcodes[0x9A] = new OpCode(Instruction.TXS, ExecutionType.SINGLE_BYTE);

        opcodes[0x98] = new OpCode(Instruction.TYA, ExecutionType.SINGLE_BYTE);

    }
}
