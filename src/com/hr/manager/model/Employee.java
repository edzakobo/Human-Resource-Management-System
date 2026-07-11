package com.hr.manager.model;

import com.hr.manager.exception.InvalidInputException;

import java.time.LocalDate;

public class Employee extends Person {
    private final String role;
    private final Department department;
    private final LocalDate hireDate;
    private double monthlySalary;
    private EmploymentStatus status;

    public Employee(String id, String name, String contact, String role, Department department,
            LocalDate hireDate, double monthlySalary, EmploymentStatus status) throws InvalidInputException {
        super(id, name, contact);
        if (blank(role)) {
            throw new InvalidInputException("Role is required.");
        }
        if (department == null) {
            throw new InvalidInputException("Department is required.");
        }
        if (hireDate == null) {
            throw new InvalidInputException("Hire date is required.");
        }
        if (monthlySalary <= 0) {
            throw new InvalidInputException("Monthly salary must be greater than zero.");
        }
        this.role = role.trim();
        this.department = department;
        this.hireDate = hireDate;
        this.monthlySalary = monthlySalary;
        this.status = status == null ? EmploymentStatus.ACTIVE : status;
    }

    public String getRole() {
        return role;
    }

    public Department getDepartment() {
        return department;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public double getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(double monthlySalary) throws InvalidInputException {
        if (monthlySalary <= 0) {
            throw new InvalidInputException("Monthly salary must be greater than zero.");
        }
        this.monthlySalary = monthlySalary;
    }

    public EmploymentStatus getStatus() {
        return status;
    }

    public void setStatus(EmploymentStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    @Override
    public String getPersonType() {
        return "Employee";
    }

    @Override
    public String toString() {
        return getId() + " - " + getName();
    }
}
