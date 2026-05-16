package dao;

import model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User login(String username, String password) {
        String sql = "SELECT u.*, r.role_name "
                + "FROM users u "
                + "LEFT JOIN roles r ON u.role_id = r.id "
                + "WHERE u.username = ? AND u.password = ? AND u.status = 'ACTIVE' "
                + "LIMIT 1";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User u = mapResultSetToUser(rs);

                rs.close();
                ps.close();
                conn.close();

                return u;
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();

        String sql = "SELECT u.*, r.role_name "
                + "FROM users u "
                + "LEFT JOIN roles r ON u.role_id = r.id "
                + "ORDER BY u.id DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                User u = mapResultSetToUser(rs);
                list.add(u);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<User> searchUsers(String keyword) {
        List<User> list = new ArrayList<>();

        String sql = "SELECT u.*, r.role_name "
                + "FROM users u "
                + "LEFT JOIN roles r ON u.role_id = r.id "
                + "WHERE u.username LIKE ? "
                + "OR u.full_name LIKE ? "
                + "OR u.phone LIKE ? "
                + "OR u.email LIKE ? "
                + "OR r.role_name LIKE ? "
                + "ORDER BY u.id DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            String key = "%" + keyword + "%";

            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            ps.setString(5, key);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                User u = mapResultSetToUser(rs);
                list.add(u);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean addUser(User u) {
        String sql = "INSERT INTO users(username, password, full_name, phone, email, role_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getPhone());
            ps.setString(5, u.getEmail());
            ps.setInt(6, u.getRoleId());
            ps.setString(7, u.getStatus());

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateUser(User u) {
        String sql;

        if (u.getPassword() == null || u.getPassword().trim().isEmpty()) {
            sql = "UPDATE users SET username = ?, full_name = ?, phone = ?, email = ?, role_id = ?, status = ? WHERE id = ?";
        } else {
            sql = "UPDATE users SET username = ?, password = ?, full_name = ?, phone = ?, email = ?, role_id = ?, status = ? WHERE id = ?";
        }

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (u.getPassword() == null || u.getPassword().trim().isEmpty()) {
                ps.setString(1, u.getUsername());
                ps.setString(2, u.getFullName());
                ps.setString(3, u.getPhone());
                ps.setString(4, u.getEmail());
                ps.setInt(5, u.getRoleId());
                ps.setString(6, u.getStatus());
                ps.setInt(7, u.getId());
            } else {
                ps.setString(1, u.getUsername());
                ps.setString(2, u.getPassword());
                ps.setString(3, u.getFullName());
                ps.setString(4, u.getPhone());
                ps.setString(5, u.getEmail());
                ps.setInt(6, u.getRoleId());
                ps.setString(7, u.getStatus());
                ps.setInt(8, u.getId());
            }

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(int id) {
        String sql = "UPDATE users SET status = 'INACTIVE' WHERE id = ?";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, id);

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private User mapResultSetToUser(ResultSet rs) {
        User u = new User();

        try {
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setPassword(rs.getString("password"));
            u.setFullName(rs.getString("full_name"));
            u.setPhone(rs.getString("phone"));
            u.setEmail(rs.getString("email"));
            u.setRoleId(rs.getInt("role_id"));
            u.setRoleName(rs.getString("role_name"));
            u.setStatus(rs.getString("status"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return u;
    }
}