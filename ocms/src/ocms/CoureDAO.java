
package ocms;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoureDAO {

    public void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS courses (" +
                "code VARCHAR(6) PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "duration VARCHAR(50) NOT NULL," +
                "price DECIMAL(10,2) NOT NULL," +
                "students INT NOT NULL DEFAULT 0" +
                ")";
        try (Connection con = DBUtil.getConnection();
             Statement st = con.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error creating table: " + e.getMessage());
        }
    }

    public String getNextCourseCode() {
        String sql = "SELECT MAX(CAST(SUBSTRING(code, 4) AS UNSIGNED)) AS maxnum " +
                "FROM courses WHERE code LIKE 'NEX%'";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int next = 1;
            if (rs.next()) {
                int max = rs.getInt("maxnum");
                if (!rs.wasNull()) next = max + 1;
            }
            return String.format("NEX%03d", next);
        } catch (SQLException e) {
            System.err.println("Error generating code: " + e.getMessage());
            return null;
        }
    }

    public Course addCourse(String name, String duration, double price) {
        String code = getNextCourseCode();
        if (code == null) return null;
        String sql = "INSERT INTO courses(code, name, duration, price, students) VALUES (?,?,?,?,0)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, duration);
            ps.setDouble(4, price);
            int affected = ps.executeUpdate();
            if (affected == 1) {
                return new Course(code, name, duration, price, 0);
            }
        } catch (SQLException e) {
            System.err.println("Error adding course: " + e.getMessage());
        }
        return null;
    }

    public Course findByCode(String code) {
        String sql = "SELECT code, name, duration, price, students FROM courses WHERE code = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error finding by code: " + e.getMessage());
        }
        return null;
    }

    public List<Course> searchByName(String namePart) {
        String sql = "SELECT code, name, duration, price, students FROM courses WHERE name LIKE ? ORDER BY name";
        List<Course> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + namePart + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching by name: " + e.getMessage());
        }
        return list;
    }

    public List<Course> listAll(String orderBy, String direction) {
        String validOrder = "name";
        if ("price".equalsIgnoreCase(orderBy)) validOrder = "price";
        if ("students".equalsIgnoreCase(orderBy)) validOrder = "students";

        String dir = "ASC";
        if ("DESC".equalsIgnoreCase(direction)) dir = "DESC";

        String sql = "SELECT code, name, duration, price, students FROM courses ORDER BY " + validOrder + " " + dir;
        List<Course> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("Error listing courses: " + e.getMessage());
        }
        return list;
    }

    public boolean incrementStudents(String code) {
        String sql = "UPDATE courses SET students = students + 1 WHERE code = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error incrementing students: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCourse(String code) {
        String sql = "DELETE FROM courses WHERE code = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error deleting course: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCourse(String code, Double newPrice, String newDuration) {
        StringBuilder sb = new StringBuilder("UPDATE courses SET ");
        boolean hasPrice = newPrice != null;
        boolean hasDuration = newDuration != null && !newDuration.isBlank();
        if (!hasPrice && !hasDuration) return false;

        if (hasPrice) sb.append("price = ?");
        if (hasPrice && hasDuration) sb.append(", ");
        if (hasDuration) sb.append("duration = ?");
        sb.append(" WHERE code = ?");

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sb.toString())) {

            int idx = 1;
            if (hasPrice) ps.setDouble(idx++, newPrice);
            if (hasDuration) ps.setString(idx++, newDuration);
            ps.setString(idx, code);

            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Error updating course: " + e.getMessage());
            return false;
        }
    }

    private Course map(ResultSet rs) throws SQLException {
        return new Course(
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("duration"),
                rs.getDouble("price"),
                rs.getInt("students")
        );
    }
}
