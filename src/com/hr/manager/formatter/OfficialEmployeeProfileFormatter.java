package com.hr.manager.formatter;

import com.hr.manager.model.Employee;

import java.time.LocalDate;

public class OfficialEmployeeProfileFormatter implements EmployeeProfileFormatter {
    @Override
    public String format(Employee employee) {
        StringBuilder builder = new StringBuilder();
        builder.append("OFFICIAL EMPLOYEE PROFILE\n");
        builder.append("=========================\n\n");
        builder.append("Generated On: ").append(LocalDate.now()).append("\n\n");
        builder.append("Employee ID: ").append(employee.getId()).append('\n');
        builder.append("Name: ").append(employee.getName()).append('\n');
        builder.append("Contact: ").append(employee.getContact()).append('\n');
        builder.append("Role: ").append(employee.getRole()).append('\n');
        builder.append("Department: ").append(employee.getDepartment().getName()).append('\n');
        builder.append("Department Manager: ").append(employee.getDepartment().getManager()).append('\n');
        builder.append("Hire Date: ").append(employee.getHireDate()).append('\n');
        builder.append("Monthly Salary: GHS ").append(String.format("%.2f", employee.getMonthlySalary())).append('\n');
        builder.append("Status: ").append(employee.getStatus().getLabel()).append("\n\n");
        builder.append("This profile is generated from the Human Resource Management System.\n");
        return builder.toString();
    }
}
