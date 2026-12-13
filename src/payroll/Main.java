package payroll;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final EmployeeDAO empDao = new EmployeeDAO();
    private static final PayrollDAO payDao = new PayrollDAO();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== EMPLOYEE PAYROLL MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Search Employee by ID");
            System.out.println("4. Update Employee");
            System.out.println("5. Delete Employee");
            System.out.println("6. Generate Payroll");
            System.out.println("7. View Payslip");
            System.out.println("8. Monthly Payroll Report");
            System.out.println("0. Exit");

            int choice = readInt("Enter choice: ");

            try {
                switch (choice) {
                    case 1 -> addEmployee();
                    case 2 -> viewAll();
                    case 3 -> search();
                    case 4 -> update();
                    case 5 -> delete();
                    case 6 -> generatePayroll();
                    case 7 -> viewPayslip();
                    case 8 -> monthlyReport();
                    case 0 -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
            }
        }
    }

    private static void addEmployee() throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Department: ");
        String dept = sc.nextLine().trim();

        System.out.print("Designation: ");
        String desig = sc.nextLine().trim();

        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();

        double basic = readDouble("Basic salary: ");

        if (name.isEmpty() || basic <= 0) {
            System.out.println("Name is required and salary must be positive.");
            return;
        }

        Employee e = new Employee(name, dept, desig, email, phone, LocalDate.now(), basic);

        if (empDao.addEmployee(e))
            System.out.println("Employee added. Employee ID = " + e.getEmpId());
    }

    private static void viewAll() throws SQLException {
        List<Employee> list = empDao.getAllEmployees();

        if (list.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }

        System.out.printf("%-5s %-20s %-15s %-18s %-12s %12s%n",
                "ID", "Name", "Department", "Designation", "Joined", "Basic");

        System.out.println("-".repeat(88));

        for (Employee e : list)
            System.out.printf("%-5d %-20s %-15s %-18s %-12s %12.2f%n",
                    e.getEmpId(), e.getName(), e.getDepartment(),
                    e.getDesignation(), e.getJoinDate(), e.getBasicSalary());
    }

    private static void search() throws SQLException {
        Employee e = empDao.getById(readInt("Employee ID: "));

        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }

        System.out.println("\nID          : " + e.getEmpId());
        System.out.println("Name        : " + e.getName());
        System.out.println("Department  : " + e.getDepartment());
        System.out.println("Designation : " + e.getDesignation());
        System.out.println("Email       : " + e.getEmail());
        System.out.println("Phone       : " + e.getPhone());
        System.out.println("Joined      : " + e.getJoinDate());
        System.out.println("Basic Salary: " + e.getBasicSalary());
    }

    private static void update() throws SQLException {
        Employee e = empDao.getById(readInt("Employee ID to update: "));

        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }

        System.out.println("(Press Enter to keep the current value)");

        System.out.print("Name [" + e.getName() + "]: ");
        String v = sc.nextLine().trim();
        if (!v.isEmpty()) e.setName(v);

        System.out.print("Department [" + e.getDepartment() + "]: ");
        v = sc.nextLine().trim();
        if (!v.isEmpty()) e.setDepartment(v);

        System.out.print("Designation [" + e.getDesignation() + "]: ");
        v = sc.nextLine().trim();
        if (!v.isEmpty()) e.setDesignation(v);

        System.out.print("Email [" + e.getEmail() + "]: ");
        v = sc.nextLine().trim();
        if (!v.isEmpty()) e.setEmail(v);

        System.out.print("Phone [" + e.getPhone() + "]: ");
        v = sc.nextLine().trim();
        if (!v.isEmpty()) e.setPhone(v);

        System.out.print("Basic salary [" + e.getBasicSalary() + "]: ");
        v = sc.nextLine().trim();

        if (!v.isEmpty()) {
            try {
                e.setBasicSalary(Double.parseDouble(v));
            } catch (NumberFormatException ex) {
                System.out.println("Invalid salary, keeping old value.");
            }
        }

        System.out.println(empDao.updateEmployee(e) ? "Employee updated." : "Update failed.");
    }

    private static void delete() throws SQLException {
        int id = readInt("Employee ID to delete: ");

        System.out.print("This also deletes their payroll records. Confirm (y/n): ");

        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }

        System.out.println(empDao.deleteEmployee(id) ? "Employee deleted." : "Employee not found.");
    }

    private static void generatePayroll() throws SQLException {
        int id = readInt("Employee ID: ");
        Employee e = empDao.getById(id);

        if (e == null) {
            System.out.println("Employee not found.");
            return;
        }

        String month = readMonth();

        if (payDao.getPayslip(id, month) != null) {
            System.out.println("Payroll already generated for this employee and month.");
            return;
        }

        Payroll p = PayrollCalculator.calculate(e, month);

        if (payDao.save(p)) {
            System.out.println("Payroll generated successfully.");
            printPayslip(p);
        }
    }

    private static void viewPayslip() throws SQLException {
        int id = readInt("Employee ID: ");
        String month = readMonth();

        Payroll p = payDao.getPayslip(id, month);

        if (p == null)
            System.out.println("No payslip found. Generate payroll first.");
        else
            printPayslip(p);
    }

    private static void monthlyReport() throws SQLException {
        String month = readMonth();
        List<Payroll> list = payDao.getMonthlyReport(month);

        if (list.isEmpty()) {
            System.out.println("No payroll records for " + month);
            return;
        }

        System.out.println("\nPAYROLL REPORT - " + month);

        System.out.printf("%-5s %-20s %11s %11s %11s%n",
                "ID", "Name", "Gross", "Deductions", "Net");

        System.out.println("-".repeat(64));

        double tg = 0, td = 0, tn = 0;

        for (Payroll p : list) {
            System.out.printf("%-5d %-20s %11.2f %11.2f %11.2f%n",
                    p.empId, p.empName, p.gross, p.totalDeductions, p.netSalary);

            tg += p.gross;
            td += p.totalDeductions;
            tn += p.netSalary;
        }

        System.out.println("-".repeat(64));
        System.out.printf("%-26s %11.2f %11.2f %11.2f%n", "TOTAL", tg, td, tn);
    }

    private static void printPayslip(Payroll p) {
        System.out.println("\n==================== PAYSLIP ====================");
        System.out.printf("Employee : %s (ID %d)%n", p.empName, p.empId);
        System.out.printf("Month    : %s%n", p.payMonth);
        System.out.println("-------------------------------------------------");

        System.out.println("EARNINGS");
        System.out.printf("  Basic Salary          : %10.2f%n", p.basic);
        System.out.printf("  HRA (20%%)             : %10.2f%n", p.hra);
        System.out.printf("  DA (10%%)              : %10.2f%n", p.da);
        System.out.printf("  Conveyance            : %10.2f%n", p.conveyance);
        System.out.printf("  Gross Salary          : %10.2f%n", p.gross);

        System.out.println("DEDUCTIONS");
        System.out.printf("  Provident Fund (12%%)  : %10.2f%n", p.pf);
        System.out.printf("  Income Tax            : %10.2f%n", p.incomeTax);
        System.out.printf("  Professional Tax      : %10.2f%n", p.professionalTax);
        System.out.printf("  Total Deductions      : %10.2f%n", p.totalDeductions);

        System.out.println("-------------------------------------------------");
        System.out.printf("NET SALARY              : %10.2f%n", p.netSalary);
        System.out.println("=================================================");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);

            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);

            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid amount.");
            }
        }
    }

    private static String readMonth() {
        while (true) {
            System.out.print("Month (YYYY-MM): ");
            String m = sc.nextLine().trim();

            if (m.matches("\\d{4}-(0[1-9]|1[0-2])"))
                return m;

            System.out.println("Invalid format. Example: 2026-12");
        }
    }
}