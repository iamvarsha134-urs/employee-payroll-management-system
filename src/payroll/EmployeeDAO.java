package payroll;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public boolean addEmployee(Employee e) throws SQLException {
        String sql = "INSERT INTO employees(name, department, designation, email, phone, join_date, basic_salary) "
                   + "VALUES (?,?,?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getDepartment());
            ps.setString(3, e.getDesignation());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getPhone());
            ps.setDate(6, Date.valueOf(e.getJoinDate()));
            ps.setDouble(7, e.getBasicSalary());

            int rows = ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) e.setEmpId(keys.getInt(1));
            }

            return rows > 0;
        }
    }

    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY emp_id";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) list.add(map(rs));
        }

        return list;
    }

    public Employee getById(int id) throws SQLException {
        String sql = "SELECT * FROM employees WHERE emp_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean updateEmployee(Employee e) throws SQLException {
        String sql = "UPDATE employees SET name=?, department=?, designation=?, email=?, phone=?, basic_salary=? "
                   + "WHERE emp_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getName());
            ps.setString(2, e.getDepartment());
            ps.setString(3, e.getDesignation());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getPhone());
            ps.setDouble(6, e.getBasicSalary());
            ps.setInt(7, e.getEmpId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteEmployee(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE emp_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setEmpId(rs.getInt("emp_id"));
        e.setName(rs.getString("name"));
        e.setDepartment(rs.getString("department"));
        e.setDesignation(rs.getString("designation"));
        e.setEmail(rs.getString("email"));
        e.setPhone(rs.getString("phone"));
        e.setJoinDate(rs.getDate("join_date").toLocalDate());
        e.setBasicSalary(rs.getDouble("basic_salary"));

        return e;
    }
}