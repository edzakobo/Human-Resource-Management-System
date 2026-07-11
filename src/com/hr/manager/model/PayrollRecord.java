package com.hr.manager.model;

import com.hr.manager.exception.InvalidInputException;

public class PayrollRecord {
    private final String period;
    private final Employee employee;
    private final double allowance;
    private final double deduction;

    public PayrollRecord(String period, Employee employee, double allowance, double deduction)
            throws InvalidInputException {
        if (period == null || period.trim().isEmpty()) {
            throw new InvalidInputException("Payroll period is required.");
        }
        if (employee == null) {
            throw new InvalidInputException("Employee is required.");
        }
        if (allowance < 0 || deduction < 0) {
            throw new InvalidInputException("Allowance and deduction cannot be negative.");
        }
        this.period = period.trim();
        this.employee = employee;
        this.allowance = allowance;
        this.deduction = deduction;
    }

    public String getPeriod() {
        return period;
    }

    public Employee getEmployee() {
        return employee;
    }

    public double getAllowance() {
        return allowance;
    }

    public double getDeduction() {
        return deduction;
    }

    public double getNetPay() {
        return employee.getMonthlySalary() + allowance - deduction;
    }
}
