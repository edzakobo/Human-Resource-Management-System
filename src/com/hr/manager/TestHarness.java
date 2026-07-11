package com.hr.manager;

import com.hr.manager.formatter.OfficialEmployeeProfileFormatter;
import com.hr.manager.model.Employee;
import com.hr.manager.model.LeaveRequest;
import com.hr.manager.model.PayrollRecord;
import com.hr.manager.service.HrService;

import java.time.LocalDate;

public class TestHarness {
    public static void main(String[] args) throws Exception {
        HrService service = new HrService();
        Employee employee = service.findEmployee("EMP-1001").orElseThrow();
        LeaveRequest leave = service.requestLeave(employee.getId(), "Medical appointment", LocalDate.of(2026, 8, 14), 2);
        service.approveLeave(leave.getId());
        PayrollRecord payroll = service.preparePayroll(employee.getId(), "August 2026", 500.00, 250.00);

        System.out.println("Employee: " + employee.getName());
        System.out.println("Department: " + employee.getDepartment().getName());
        System.out.println("Leave status: " + (leave.isApproved() ? "Approved" : "Pending"));
        System.out.printf("Net pay: GHS %.2f%n", payroll.getNetPay());
        System.out.println(new OfficialEmployeeProfileFormatter().format(employee).split("\\n")[0]);
    }
}
