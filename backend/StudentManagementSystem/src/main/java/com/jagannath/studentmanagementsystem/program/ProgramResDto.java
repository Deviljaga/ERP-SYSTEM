package com.jagannath.studentmanagementsystem.program;

public record ProgramResDto(
        Long id,
        String programName
) {
    public static ProgramResDto from(Program program){
        return new ProgramResDto(
          program.getId(),
          program.getProgramName()
        );
    }
}
