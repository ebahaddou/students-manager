package com.vinsguru.students.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(
        @NotBlank String name,
        @Min(1) @Max(150) int age,
        @NotBlank String studentClass) {
}
