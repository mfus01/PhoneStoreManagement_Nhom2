package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;

public class ReportDAO {

    public double getTotalRevenue() {
        String sql = "SELECT IFNULL(SUM(final_amount), 0) AS total_revenue FROM orders";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double total = rs.getDouble("total_revenue");

                rs.close();
                ps.close();
                conn.close();

                return total;
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalOrders() {
        String sql = "SELECT COUNT(*) AS total_orders FROM orders";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total_orders");

                rs.close();
                ps.close();
                conn.close();

                return total;
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalSoldProducts() {
        String sql = "SELECT IFNULL(SUM(quantity), 0) AS total_sold FROM order_details";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total_sold");

                rs.close();
                ps.close();
                conn.close();

                return total;
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getLowStockCount() {
        String sql = "SELECT COUNT(*) AS total_low_stock FROM products WHERE quantity <= 5 AND status = 'ACTIVE'";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total = rs.getInt("total_low_stock");

                rs.close();
                ps.close();
                conn.close();

                return total;
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public DefaultTableModel getOrderTableModel() {
        String[] columns = {
            "Mã HĐ", "Ngày bán", "Khách hàng", "SĐT", "Nhân viên", "Tổng tiền", "Giảm giá", "Thành tiền", "Ghi chú"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        String sql = "SELECT o.id, o.order_date, c.name AS customer_name, c.phone, "
                + "u.full_name AS user_name, o.total_amount, o.discount, o.final_amount, o.note "
                + "FROM orders o "
                + "LEFT JOIN customers c ON o.customer_id = c.id "
                + "LEFT JOIN users u ON o.user_id = u.id "
                + "ORDER BY o.id DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("order_date"),
                    rs.getString("customer_name"),
                    rs.getString("phone"),
                    rs.getString("user_name"),
                    rs.getDouble("total_amount"),
                    rs.getDouble("discount"),
                    rs.getDouble("final_amount"),
                    rs.getString("note")
                };

                model.addRow(row);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return model;
    }

    public DefaultTableModel getOrderDetailTableModel(int orderId) {
        String[] columns = {
            "Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0);

        String sql = "SELECT p.code, p.name, od.quantity, od.price, od.total "
                + "FROM order_details od "
                + "LEFT JOIN products p ON od.product_id = p.id "
                + "WHERE od.order_id = ?";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, orderId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("code"),
                    rs.getString("name"),
                    rs.getInt("quantity"),
                    rs.getDouble("price"),
                    rs.getDouble("total")
                };

                model.addRow(row);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return model;
    }
}