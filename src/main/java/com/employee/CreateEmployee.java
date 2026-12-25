package com.employee;

public record CreateEmployee(@EmployeeField String name, @EmployeeField String role) {
    Employee toEmployee() {
        return new Employee(name.strip(), role.strip());
    }
}
