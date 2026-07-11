package com.hr.manager.formatter;

import com.hr.manager.model.Employee;

public class SummaryEmployeeProfileFormatter implements EmployeeProfileFormatter {
    @Override
    public String format(Employee employee) {
        return "EMPLOYEE SUMMARY\n"
                + "ID: " + employee.getId() + "\n"
                + "Name: " + employee.getName() + "\n"
                + "Role: " + employee.getRole() + "\n"
                + "Department: " + employee.getDepartment().getName() + "\n"
                + "Status: " + employee.getStatus().getLabel() + "\n";
    }
}
