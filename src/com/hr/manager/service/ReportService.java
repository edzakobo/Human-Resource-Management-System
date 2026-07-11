package com.hr.manager.service;

import com.hr.manager.model.Department;
import com.hr.manager.model.Employee;
import com.hr.manager.model.EmploymentStatus;
import com.hr.manager.model.LeaveRequest;
import com.hr.manager.model.PayrollRecord;

public class ReportService {
    private final HrService hrService;

    public ReportService(HrService hrService) {
        this.hrService = hrService;
    }

    public String buildStaffReport() {
        StringBuilder report = new StringBuilder();
        report.append("HUMAN RESOURCE STAFF REPORT\n");
        report.append("===========================\n\n");
        report.append("Total employees: ").append(hrService.getEmployees().size()).append('\n');
        report.append("Active employees: ").append(hrService.countByStatus(EmploymentStatus.ACTIVE)).append('\n');
        report.append("Employees on leave: ").append(hrService.countByStatus(EmploymentStatus.ON_LEAVE)).append('\n');
        report.append("Employees on probation: ").append(hrService.countByStatus(EmploymentStatus.PROBATION)).append("\n\n");

        for (Employee employee : hrService.getEmployees()) {
            report.append(employee.getId()).append(" | ")
                    .append(employee.getName()).append(" | ")
                    .append(employee.getRole()).append(" | ")
                    .append(employee.getDepartment().getName()).append(" | ")
                    .append(employee.getStatus().getLabel()).append('\n');
        }
        return report.toString();
    }

    public String buildDepartmentReport() {
        StringBuilder report = new StringBuilder();
        report.append("DEPARTMENT SUMMARY\n");
        report.append("==================\n\n");
        for (Department department : hrService.getDepartments()) {
            int count = 0;
            for (Employee employee : hrService.getEmployees()) {
                if (employee.getDepartment().getCode().equals(department.getCode())) {
                    count++;
                }
            }
            report.append(department.getCode()).append(" | ")
                    .append(department.getName()).append(" | Manager: ")
                    .append(department.getManager()).append(" | Staff: ")
                    .append(count).append('\n');
        }
        return report.toString();
    }

    public String buildLeavePayrollReport() {
        StringBuilder report = new StringBuilder();
        report.append("LEAVE AND PAYROLL REPORT\n");
        report.append("========================\n\n");
        report.append("Leave Requests\n");
        for (LeaveRequest request : hrService.getLeaveRequests()) {
            report.append("- ").append(request.getId()).append(" | ")
                    .append(request.getEmployee().getName()).append(" | ")
                    .append(request.getReason()).append(" | ")
                    .append(request.getDays()).append(" days | ")
                    .append(request.isApproved() ? "Approved" : "Pending").append('\n');
        }
        report.append("\nPayroll Records\n");
        for (PayrollRecord record : hrService.getPayrollRecords()) {
            report.append("- ").append(record.getPeriod()).append(" | ")
                    .append(record.getEmployee().getName()).append(" | Net Pay: GHS ")
                    .append(String.format("%.2f", record.getNetPay())).append('\n');
        }
        report.append("\nTotal prepared payroll: GHS ")
                .append(String.format("%.2f", hrService.totalPayroll())).append('\n');
        return report.toString();
    }
}
