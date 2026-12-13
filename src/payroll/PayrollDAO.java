package payroll;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PayrollDAO {

    public boolean save(Payroll p) throws SQLException {
        String sql = "INSERT INTO payroll(emp_id, pay_month, basic, hra, da, conveyance, gross, "
                   + "pf, income_tax, professional_tax, total_deductions, net_salary) "
                   + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.empId);
            ps.setString(2, p.payMonth);
            ps.setDouble(3, p.basic);
            ps.setDouble(4, p.hra);
            ps.setDouble(5, p.da);
            ps.setDouble(6, p.conveyance);
            ps.setDouble(7, p.gross);
            ps.setDouble(8, p.pf);
            ps.setDouble(9, p.incomeTax);
            ps.setDouble(10, p.professionalTax);
            ps.setDouble(11, p.totalDeductions);
            ps.setDouble(12, p.netSalary);

            return ps.executeUpdate() > 0;
        }
    }

    public Payroll getPayslip(int empId, String month) throws SQLException {
        String sql = "SELECT p.*, e.name FROM payroll p JOIN employees e ON p.emp_id = e.emp_id "
                   + "WHERE p.emp_id = ? AND p.pay_month = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.setString(2, month);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Payroll> getMonthlyReport(String month) throws SQLException {
        List<Payroll> list = new ArrayList<>();
        String sql = "SELECT p.*, e.name FROM payroll p JOIN employees e ON p.emp_id = e.emp_id "
                   + "WHERE p.pay_month = ? ORDER BY p.emp_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, month);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }

        return list;
    }

    private Payroll map(ResultSet rs) throws SQLException {
        Payroll p = new Payroll();
        p.empId = rs.getInt("emp_id");
        p.empName = rs.getString("name");
        p.payMonth = rs.getString("pay_month");
        p.basic = rs.getDouble("basic");
        p.hra = rs.getDouble("hra");
        p.da = rs.getDouble("da");
        p.conveyance = rs.getDouble("conveyance");
        p.gross = rs.getDouble("gross");
        p.pf = rs.getDouble("pf");
        p.incomeTax = rs.getDouble("income_tax");
        p.professionalTax = rs.getDouble("professional_tax");
        p.totalDeductions = rs.getDouble("total_deductions");
        p.netSalary = rs.getDouble("net_salary");

        return p;
    }
}