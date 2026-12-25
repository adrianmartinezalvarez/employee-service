package com.employee;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateEmployeeTest {
    @Test
    void normalizesBothFieldsWithoutSupplyingAnIdentifier() {
        Employee employee = new CreateEmployee("  Ana María  ", "  Designer ").toEmployee();
        assertEquals("Ana María", employee.getName());
        assertEquals("Designer", employee.getRole());
        assertNull(employee.getId());
        assertEquals(new Employee("Ana María", "Designer"), employee);
    }

    @Test
    void limitsFieldsAndRejectsBlankOrMultilineValues() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertTrue(validator.validate(new CreateEmployee("A".repeat(100), "Analyst")).isEmpty());
            assertFalse(validator.validate(new CreateEmployee("A".repeat(101), "Analyst")).isEmpty());
            assertFalse(validator.validate(new CreateEmployee(" ", "Analyst")).isEmpty());
            assertFalse(validator.validate(new CreateEmployee("Sam", null)).isEmpty());
            assertFalse(validator.validate(new CreateEmployee("Sam", "A\nB")).isEmpty());
            assertFalse(validator.validate(new CreateEmployee("Sam", "A\u2028B")).isEmpty());
        }
    }
}
