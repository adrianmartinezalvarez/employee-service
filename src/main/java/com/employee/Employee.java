package com.employee;

import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Employee {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "job_role", nullable = false, length = 100)
    private String role;

    protected Employee() {
        // Used by JPA when loading a row.
    }

    public Employee(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, role);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Employee employee
                && Objects.equals(id, employee.id)
                && Objects.equals(name, employee.name)
                && Objects.equals(role, employee.role);
    }
}
