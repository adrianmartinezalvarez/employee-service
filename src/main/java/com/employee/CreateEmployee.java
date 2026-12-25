package com.employee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateEmployee(
        @NotBlank @Size(max = 100) @Pattern(regexp = PRINTABLE) String name,
        @NotBlank @Size(max = 100) @Pattern(regexp = PRINTABLE) String role) {

    private static final String PRINTABLE = "[^\\p{Cc}\\p{Zl}\\p{Zp}]+";

    Employee toEmployee() {
        return new Employee(name.strip(), role.strip());
    }
}
