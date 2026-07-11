package com.hr.manager.model;

import com.hr.manager.exception.InvalidInputException;

import java.time.LocalDate;

public class LeaveRequest {
    private final String id;
    private final Employee employee;
    private final String reason;
    private final LocalDate startDate;
    private final int days;
    private boolean approved;

    public LeaveRequest(String id, Employee employee, String reason, LocalDate startDate, int days)
            throws InvalidInputException {
        if (isBlank(id)) {
            throw new InvalidInputException("Leave ID is required.");
        }
        if (employee == null) {
            throw new InvalidInputException("Employee is required.");
        }
        if (isBlank(reason)) {
            throw new InvalidInputException("Leave reason is required.");
        }
        if (startDate == null) {
            throw new InvalidInputException("Start date is required.");
        }
        if (days <= 0) {
            throw new InvalidInputException("Leave days must be greater than zero.");
        }
        this.id = id.trim();
        this.employee = employee;
        this.reason = reason.trim();
        this.startDate = startDate;
        this.days = days;
    }

    public void approve() {
        approved = true;
        employee.setStatus(EmploymentStatus.ON_LEAVE);
    }

    public String getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public String getReason() {
        return reason;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public int getDays() {
        return days;
    }

    public boolean isApproved() {
        return approved;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
