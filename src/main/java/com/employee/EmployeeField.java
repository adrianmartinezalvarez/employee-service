package com.employee;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@NotBlank
@Size(max = 100)
@Pattern(regexp = "[^\\p{Cc}\\p{Zl}\\p{Zp}]+")
@ReportAsSingleViolation
public @interface EmployeeField {
    String message() default "Use a nonblank, single-line value up to 100 characters.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
