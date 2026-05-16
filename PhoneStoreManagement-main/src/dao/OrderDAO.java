package dao;

import model.OrderDetail;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class OrderDAO {

    public boolean saveOrder(int customerId, int userId, double totalAmount, double discount, double finalAmount, String note, List<OrderDetail> details) {
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlOrder = "INSERT INTO orders(customer_id, user_id, total_amount, discount, final_amount, note) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);

            psOrder.setInt(1, customerId);
            psOrder.setInt(2, userId);
            psOrder.setDouble(3, totalAmount);
            psOrder.setDouble(4, discount);
            psOrder.setDouble(5, finalAmount);
            psOrder.setString(6, note);

            psOrder.executeUpdate();

            ResultSet generatedKeys = psOrder.getGeneratedKeys();

            int orderId = 0;

            if (generatedKeys.next()) {
                orderId = generatedKeys.getInt(1);
            }

            String sqlDetail = "INSERT INTO order_details(order_id, product_id, quantity, price, total) VALUES (?, ?, ?, ?, ?)";
            String sqlUpdateProduct = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
            String sqlStockLog = "INSERT INTO stock_logs(product_id, user_id, type, quantity, note) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement psUpdateProduct = conn.prepareStatement(sqlUpdateProduct);
            PreparedStatement psStockLog = conn.prepareStatement(sqlStockLog);

            for (OrderDetail d : details) {
                psUpdateProduct.setInt(1, d.getQuantity());
                psUpdateProduct.setInt(2, d.getProductId());
                psUpdateProduct.setInt(3, d.getQuantity());

                int updated = psUpdateProduct.executeUpdate();

                if (updated == 0) {
                    conn.rollback();
                    return false;
                }

                psDetail.setInt(1, orderId);
                psDetail.setInt(2, d.getProductId());
                psDetail.setInt(3, d.getQuantity());
                psDetail.setDouble(4, d.getPrice());
                psDetail.setDouble(5, d.getTotal());
                psDetail.executeUpdate();

                psStockLog.setInt(1, d.getProductId());
                psStockLog.setInt(2, userId);
                psStockLog.setString(3, "EXPORT");
                psStockLog.setInt(4, d.getQuantity());
                psStockLog.setString(5, "Xuất hàng từ hóa đơn #" + orderId);
                psStockLog.executeUpdate();
            }

            conn.commit();

            generatedKeys.close();
            psOrder.close();
            psDetail.close();
            psUpdateProduct.close();
            psStockLog.close();
            conn.close();

            return true;

        } catch (Exception e) {
            e.printStackTrace();

            try {
                if (conn != null) {
                    conn.rollback();
                    conn.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            return false;
        }
    }
}