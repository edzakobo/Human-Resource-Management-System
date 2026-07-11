package com.hr.manager.service;

import com.hr.manager.exception.InvalidInputException;
import com.hr.manager.model.Department;
import com.hr.manager.model.Employee;
import com.hr.manager.model.EmploymentStatus;
import com.hr.manager.model.LeaveRequest;
import com.hr.manager.model.PayrollRecord;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class HrService {
    private final List<Department> departments = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();
    private final List<LeaveRequest> leaveRequests = new ArrayList<>();
    private final List<PayrollRecord> payrollRecords = new ArrayList<>();
    private int leaveSequence = 3004;

    public HrService() {
        seedData();
    }

    public List<Department> getDepartments() {
        return Collections.unmodifiableList(departments);
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(employees);
    }

    public List<LeaveRequest> getLeaveRequests() {
        return Collections.unmodifiableList(leaveRequests);
    }

    public List<PayrollRecord> getPayrollRecords() {
        return Collections.unmodifiableList(payrollRecords);
    }

    public Department addDepartment(String code, String name, String manager) throws InvalidInputException {
        if (findDepartment(code).isPresent()) {
            throw new InvalidInputException("Department code already exists.");
        }
        Department department = new Department(code, name, manager);
        departments.add(department);
        return department;
    }

    public Employee addEmployee(String id, String name, String contact, String role, String departmentCode,
            LocalDate hireDate, double salary, EmploymentStatus status) throws InvalidInputException {
        if (findEmployee(id).isPresent()) {
            throw new InvalidInputException("Employee ID already exists.");
        }
        Department department = findDepartment(departmentCode)
                .orElseThrow(() -> new InvalidInputException("Department code was not found."));
        Employee employee = new Employee(id, name, contact, role, department, hireDate, salary, status);
        employees.add(employee);
        return employee;
    }

    public LeaveRequest requestLeave(String employeeId, String reason, LocalDate startDate, int days)
            throws InvalidInputException {
        Employee employee = findEmployee(employeeId)
                .orElseThrow(() -> new InvalidInputException("Employee ID was not found."));
        LeaveRequest request = new LeaveRequest("LVR-" + leaveSequence++, employee, reason, startDate, days);
        leaveRequests.add(request);
        return request;
    }

    public void approveLeave(String leaveId) throws InvalidInputException {
        LeaveRequest request = findLeaveRequest(leaveId)
                .orElseThrow(() -> new InvalidInputException("Leave request was not found."));
        request.approve();
    }

    public PayrollRecord preparePayroll(String employeeId, String period, double allowance, double deduction)
            throws InvalidInputException {
        Employee employee = findEmployee(employeeId)
                .orElseThrow(() -> new InvalidInputException("Employee ID was not found."));
        PayrollRecord record = new PayrollRecord(period, employee, allowance, deduction);
        payrollRecords.add(record);
        return record;
    }

    public Optional<Employee> findEmployee(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Employee employee : employees) {
            if (employee.getId().equalsIgnoreCase(id.trim())) {
                return Optional.of(employee);
            }
        }
        return Optional.empty();
    }

    public Optional<Department> findDepartment(String code) {
        if (code == null) {
            return Optional.empty();
        }
        for (Department department : departments) {
            if (department.getCode().equalsIgnoreCase(code.trim())) {
                return Optional.of(department);
            }
        }
        return Optional.empty();
    }

    public Optional<LeaveRequest> findLeaveRequest(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (LeaveRequest request : leaveRequests) {
            if (request.getId().equalsIgnoreCase(id.trim())) {
                return Optional.of(request);
            }
        }
        return Optional.empty();
    }

    public int countByStatus(EmploymentStatus status) {
        int count = 0;
        for (Employee employee : employees) {
            if (employee.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    public double totalPayroll() {
        double total = 0.0;
        for (PayrollRecord record : payrollRecords) {
            total += record.getNetPay();
        }
        return total;
    }

    private void seedData() {
        try {
            addDepartment("ADM", "Administration", "Mrs. Rita Gavor");
            addDepartment("FIN", "Finance", "Mr. Kwame Torsu");
            addDepartment("OPS", "Operations", "Ms. Adjoa Nyarko");
            addDepartment("ICT", "Information Technology", "Mr. Julius Anane");

            addEmployee("EMP-1001", "Dzakobo Emmanuel", "emmanuel.dzakobo@example.com", "HR Officer", "ADM",
                    LocalDate.of(2024, 9, 2), 5200.00, EmploymentStatus.ACTIVE);
            addEmployee("EMP-1002", "Rebecca Naa Ayorkor", "rebecca.ayorkor@example.com", "Payroll Assistant", "FIN",
                    LocalDate.of(2023, 6, 12), 4600.00, EmploymentStatus.ACTIVE);
            addEmployee("EMP-1003", "Samuel Kofi Edusei", "samuel.edusei@example.com", "Operations Supervisor", "OPS",
                    LocalDate.of(2022, 1, 17), 6100.00, EmploymentStatus.ACTIVE);
            addEmployee("EMP-1004", "Mavis Afua Boadi", "mavis.boadi@example.com", "Systems Support Officer", "ICT",
                    LocalDate.of(2025, 2, 3), 4800.00, EmploymentStatus.PROBATION);

            LeaveRequest leave = requestLeave("EMP-1002", "Annual leave", LocalDate.of(2026, 8, 5), 10);
            approveLeave(leave.getId());
            preparePayroll("EMP-1001", "July 2026", 350.00, 220.00);
            preparePayroll("EMP-1003", "July 2026", 450.00, 300.00);
        } catch (InvalidInputException ex) {
            throw new IllegalStateException("Seed data failed: " + ex.getMessage(), ex);
        }
    }
}
