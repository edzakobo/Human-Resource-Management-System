package com.hr.manager.gui;

import com.hr.manager.exception.InvalidInputException;
import com.hr.manager.formatter.EmployeeProfileFormatter;
import com.hr.manager.formatter.OfficialEmployeeProfileFormatter;
import com.hr.manager.formatter.SummaryEmployeeProfileFormatter;
import com.hr.manager.model.Department;
import com.hr.manager.model.Employee;
import com.hr.manager.model.EmploymentStatus;
import com.hr.manager.model.LeaveRequest;
import com.hr.manager.model.PayrollRecord;
import com.hr.manager.service.AuthService;
import com.hr.manager.service.HrService;
import com.hr.manager.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final HrService hrService = new HrService();
    private final ReportService reportService = new ReportService(hrService);
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private DefaultTableModel employeeModel;
    private DefaultTableModel leaveModel;
    private DefaultTableModel payrollModel;
    private JTable employeeTable;
    private JTextField selectedEmployeeField;
    private JTextArea profileArea;
    private JTextArea reportArea;
    private JRadioButton officialRadio;

    public MainFrame() {
        super("Human Resource Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        root.add(buildLogin(), "login");
        root.add(buildWorkspace(), "workspace");
        setContentPane(root);
        cards.show(root, "login");
    }

    private JPanel buildLogin() {
        JPanel page = AppTheme.page();
        page.setLayout(new GridBagLayout());
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(34, 44, 34, 44)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel title = AppTheme.title("Human Resource Management System");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        box.add(title, gbc);
        gbc.gridy++;
        JLabel sub = AppTheme.muted("Staff records, leave requests, payroll preparation, and HR reports");
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        sub.setBorder(BorderFactory.createEmptyBorder(8, 0, 24, 0));
        box.add(sub, gbc);

        JTextField username = new JTextField("hrmanager", 24);
        JPasswordField pin = new JPasswordField("4516", 24);
        styleInput(username);
        styleInput(pin);
        gbc.gridy++;
        box.add(labeled("Username", username), gbc);
        gbc.gridy++;
        box.add(Box.createVerticalStrut(10), gbc);
        gbc.gridy++;
        box.add(labeled("PIN", pin), gbc);
        gbc.gridy++;
        box.add(Box.createVerticalStrut(18), gbc);
        JButton login = AppTheme.primaryButton("Login to HR Desk");
        login.setFont(new Font("Segoe UI", Font.BOLD, 16));
        login.addActionListener(event -> {
            try {
                authService.login(username.getText(), new String(pin.getPassword()));
                refreshAll();
                cards.show(root, "workspace");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        gbc.gridy++;
        box.add(login, gbc);
        page.add(box);
        return page;
    }

    private JPanel buildWorkspace() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(AppTheme.BACKGROUND);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("HR Operations Desk");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel sub = new JLabel("Manage employees, departments, leave, payroll, and reports");
        sub.setForeground(new Color(232, 225, 237));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JPanel stack = new JPanel(new GridLayout(2, 1));
        stack.setOpaque(false);
        stack.add(title);
        stack.add(sub);
        JButton logout = AppTheme.warningButton("Logout");
        logout.addActionListener(event -> cards.show(root, "login"));
        header.add(stack, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("Staff Directory", buildDirectoryTab());
        tabs.addTab("Register Employee", buildEmployeeTab());
        tabs.addTab("Leave & Payroll", buildLeavePayrollTab());
        tabs.addTab("Reports", buildReportsTab());

        page.add(header, BorderLayout.NORTH);
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildDirectoryTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(12, 12));
        employeeModel = new DefaultTableModel(new Object[] { "ID", "Name", "Role", "Department", "Salary", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(employeeModel);
        configureTable(employeeTable);
        panel.add(tablePanel("Employee Directory", employeeTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        selectedEmployeeField = new JTextField(16);
        styleInput(selectedEmployeeField);
        JButton use = AppTheme.primaryButton("Use Selected Employee");
        use.addActionListener(event -> {
            int row = employeeTable.getSelectedRow();
            if (row >= 0) {
                selectedEmployeeField.setText(employeeModel.getValueAt(row, 0).toString());
            }
        });
        JButton profile = AppTheme.accentButton("Generate Profile");
        profile.addActionListener(event -> generateProfile());
        actions.add(new JLabel("Employee ID"));
        actions.add(selectedEmployeeField);
        actions.add(use);
        actions.add(profile);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildEmployeeTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(14, 14));
        panel.add(AppTheme.title("Register Employee and Department"), BorderLayout.NORTH);
        JPanel forms = new JPanel(new GridLayout(1, 2, 16, 0));
        forms.setOpaque(false);
        forms.add(buildDepartmentForm());
        forms.add(buildEmployeeForm());
        panel.add(forms, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildDepartmentForm() {
        JPanel panel = whitePanel("New Department");
        JPanel form = new JPanel(new GridLayout(3, 1, 8, 8));
        form.setOpaque(false);
        JTextField code = new JTextField();
        JTextField name = new JTextField();
        JTextField manager = new JTextField();
        JTextField[] fields = { code, name, manager };
        for (JTextField field : fields) {
            styleInput(field);
        }
        form.add(labeled("Department Code", code));
        form.add(labeled("Department Name", name));
        form.add(labeled("Manager", manager));
        JButton save = AppTheme.accentButton("Save Department");
        save.addActionListener(event -> {
            try {
                hrService.addDepartment(code.getText(), name.getText(), manager.getText());
                clear(fields);
                refreshAll();
                JOptionPane.showMessageDialog(this, "Department saved.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        panel.add(form, BorderLayout.CENTER);
        panel.add(save, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildEmployeeForm() {
        JPanel panel = whitePanel("New Employee");
        JPanel form = new JPanel(new GridLayout(8, 1, 8, 8));
        form.setOpaque(false);
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField contact = new JTextField();
        JTextField role = new JTextField();
        JTextField dept = new JTextField("ADM");
        JTextField hireDate = new JTextField(LocalDate.now().toString());
        JTextField salary = new JTextField("3500");
        JComboBox<EmploymentStatus> status = new JComboBox<>(EmploymentStatus.values());
        JTextField[] fields = { id, name, contact, role, dept, hireDate, salary };
        for (JTextField field : fields) {
            styleInput(field);
        }
        form.add(labeled("Employee ID", id));
        form.add(labeled("Full Name", name));
        form.add(labeled("Contact", contact));
        form.add(labeled("Role", role));
        form.add(labeled("Department Code", dept));
        form.add(labeled("Hire Date (YYYY-MM-DD)", hireDate));
        form.add(labeled("Monthly Salary", salary));
        form.add(status);
        JButton save = AppTheme.accentButton("Save Employee");
        save.addActionListener(event -> {
            try {
                hrService.addEmployee(id.getText(), name.getText(), contact.getText(), role.getText(),
                        dept.getText(), LocalDate.parse(hireDate.getText().trim()),
                        Double.parseDouble(salary.getText().trim()), (EmploymentStatus) status.getSelectedItem());
                clear(fields);
                dept.setText("ADM");
                hireDate.setText(LocalDate.now().toString());
                salary.setText("3500");
                refreshAll();
                JOptionPane.showMessageDialog(this, "Employee saved.");
            } catch (DateTimeParseException ex) {
                showError("Hire date must follow YYYY-MM-DD.");
            } catch (NumberFormatException ex) {
                showError("Salary must be numeric.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        panel.add(form, BorderLayout.CENTER);
        panel.add(save, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildLeavePayrollTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(12, 12));
        JPanel forms = new JPanel(new GridLayout(1, 2, 16, 0));
        forms.setOpaque(false);
        forms.add(buildLeaveForm());
        forms.add(buildPayrollForm());

        leaveModel = new DefaultTableModel(new Object[] { "Leave ID", "Employee", "Reason", "Start", "Days", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        payrollModel = new DefaultTableModel(new Object[] { "Period", "Employee", "Allowance", "Deduction", "Net Pay" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable leaveTable = new JTable(leaveModel);
        JTable payrollTable = new JTable(payrollModel);
        configureTable(leaveTable);
        configureTable(payrollTable);
        JPanel tables = new JPanel(new GridLayout(1, 2, 12, 0));
        tables.setOpaque(false);
        tables.add(tablePanel("Leave Requests", leaveTable));
        tables.add(tablePanel("Payroll Records", payrollTable));
        panel.add(forms, BorderLayout.NORTH);
        panel.add(tables, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLeaveForm() {
        JPanel panel = whitePanel("Request / Approve Leave");
        JPanel form = new JPanel(new GridLayout(5, 1, 8, 8));
        form.setOpaque(false);
        JTextField employeeId = new JTextField();
        JTextField reason = new JTextField("Annual leave");
        JTextField start = new JTextField(LocalDate.now().plusDays(7).toString());
        JTextField days = new JTextField("5");
        JTextField leaveId = new JTextField();
        JTextField[] fields = { employeeId, reason, start, days, leaveId };
        for (JTextField field : fields) {
            styleInput(field);
        }
        form.add(labeled("Employee ID", employeeId));
        form.add(labeled("Reason", reason));
        form.add(labeled("Start Date", start));
        form.add(labeled("Days", days));
        form.add(labeled("Leave ID to Approve", leaveId));
        JButton request = AppTheme.accentButton("Create Leave Request");
        request.addActionListener(event -> {
            try {
                LeaveRequest leave = hrService.requestLeave(employeeId.getText(), reason.getText(),
                        LocalDate.parse(start.getText().trim()), Integer.parseInt(days.getText().trim()));
                leaveId.setText(leave.getId());
                refreshAll();
                JOptionPane.showMessageDialog(this, "Leave request created: " + leave.getId());
            } catch (DateTimeParseException ex) {
                showError("Start date must follow YYYY-MM-DD.");
            } catch (NumberFormatException ex) {
                showError("Days must be numeric.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        JButton approve = AppTheme.warningButton("Approve Leave");
        approve.addActionListener(event -> {
            try {
                hrService.approveLeave(leaveId.getText());
                refreshAll();
                JOptionPane.showMessageDialog(this, "Leave approved.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        buttons.add(request);
        buttons.add(approve);
        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildPayrollForm() {
        JPanel panel = whitePanel("Prepare Payroll");
        JPanel form = new JPanel(new GridLayout(4, 1, 8, 8));
        form.setOpaque(false);
        JTextField employeeId = new JTextField();
        JTextField period = new JTextField("July 2026");
        JTextField allowance = new JTextField("250");
        JTextField deduction = new JTextField("100");
        JTextField[] fields = { employeeId, period, allowance, deduction };
        for (JTextField field : fields) {
            styleInput(field);
        }
        form.add(labeled("Employee ID", employeeId));
        form.add(labeled("Period", period));
        form.add(labeled("Allowance", allowance));
        form.add(labeled("Deduction", deduction));
        JButton prepare = AppTheme.accentButton("Prepare Payroll");
        prepare.addActionListener(event -> {
            try {
                hrService.preparePayroll(employeeId.getText(), period.getText(),
                        Double.parseDouble(allowance.getText().trim()),
                        Double.parseDouble(deduction.getText().trim()));
                refreshAll();
                JOptionPane.showMessageDialog(this, "Payroll prepared.");
            } catch (NumberFormatException ex) {
                showError("Allowance and deduction must be numeric.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        panel.add(form, BorderLayout.CENTER);
        panel.add(prepare, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(12, 12));
        panel.add(AppTheme.title("HR Reports and Employee Profile"), BorderLayout.NORTH);
        profileArea = textArea();
        reportArea = textArea();
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setOpaque(false);
        center.add(scrollPanel("Employee Profile", profileArea));
        center.add(scrollPanel("Reports", reportArea));
        officialRadio = new JRadioButton("Official profile", true);
        JRadioButton summaryRadio = new JRadioButton("Summary profile");
        ButtonGroup group = new ButtonGroup();
        group.add(officialRadio);
        group.add(summaryRadio);
        JButton profile = AppTheme.primaryButton("Generate Profile");
        profile.addActionListener(event -> generateProfile());
        JButton staff = AppTheme.accentButton("Staff Report");
        staff.addActionListener(event -> reportArea.setText(reportService.buildStaffReport()));
        JButton dept = AppTheme.accentButton("Department Report");
        dept.addActionListener(event -> reportArea.setText(reportService.buildDepartmentReport()));
        JButton payroll = AppTheme.warningButton("Leave/Payroll Report");
        payroll.addActionListener(event -> reportArea.setText(reportService.buildLeavePayrollReport()));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(officialRadio);
        actions.add(summaryRadio);
        actions.add(profile);
        actions.add(staff);
        actions.add(dept);
        actions.add(payroll);
        panel.add(center, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshAll() {
        if (employeeModel != null) {
            employeeModel.setRowCount(0);
            for (Employee employee : hrService.getEmployees()) {
                employeeModel.addRow(new Object[] {
                        employee.getId(), employee.getName(), employee.getRole(), employee.getDepartment().getName(),
                        String.format("GHS %.2f", employee.getMonthlySalary()), employee.getStatus().getLabel()
                });
            }
        }
        if (leaveModel != null) {
            leaveModel.setRowCount(0);
            for (LeaveRequest request : hrService.getLeaveRequests()) {
                leaveModel.addRow(new Object[] {
                        request.getId(), request.getEmployee().getName(), request.getReason(),
                        request.getStartDate(), request.getDays(), request.isApproved() ? "Approved" : "Pending"
                });
            }
        }
        if (payrollModel != null) {
            payrollModel.setRowCount(0);
            for (PayrollRecord record : hrService.getPayrollRecords()) {
                payrollModel.addRow(new Object[] {
                        record.getPeriod(), record.getEmployee().getName(),
                        String.format("%.2f", record.getAllowance()),
                        String.format("%.2f", record.getDeduction()),
                        String.format("GHS %.2f", record.getNetPay())
                });
            }
        }
        if (reportArea != null) {
            reportArea.setText(reportService.buildStaffReport());
        }
    }

    private void generateProfile() {
        if (profileArea == null) {
            JOptionPane.showMessageDialog(this, "Open the Reports tab to view the generated profile.");
        }
        try {
            Employee employee = hrService.findEmployee(selectedEmployeeField.getText())
                    .orElseThrow(() -> new InvalidInputException("Enter or select a valid Employee ID."));
            EmployeeProfileFormatter formatter = officialRadio == null || officialRadio.isSelected()
                    ? new OfficialEmployeeProfileFormatter()
                    : new SummaryEmployeeProfileFormatter();
            if (profileArea != null) {
                profileArea.setText(formatter.format(employee));
                profileArea.setCaretPosition(0);
            }
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private JPanel tablePanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        panel.add(AppTheme.section(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel scrollPanel(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(AppTheme.section(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private JPanel whitePanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        panel.add(AppTheme.section(title), BorderLayout.NORTH);
        return panel;
    }

    private JPanel labeled(String label, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.BOLD, 13));
        text.setForeground(AppTheme.TEXT);
        panel.add(text, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(AppTheme.TEXT);
        AppTheme.soften(field);
    }

    private void configureTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
    }

    private void clear(JTextField[] fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.ERROR_MESSAGE);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainFrame().setVisible(true);
        });
    }
}
