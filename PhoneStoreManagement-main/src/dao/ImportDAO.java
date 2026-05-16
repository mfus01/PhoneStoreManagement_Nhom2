package dao;

import model.ImportDetail;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class ImportDAO {

    public boolean saveImportReceipt(int supplierId, int userId, double totalAmount, String note, List<ImportDetail> details) {
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlReceipt = "INSERT INTO import_receipts(supplier_id, user_id, total_amount, note) VALUES (?, ?, ?, ?)";
            PreparedStatement psReceipt = conn.prepareStatement(sqlReceipt, Statement.RETURN_GENERATED_KEYS);

            psReceipt.setInt(1, supplierId);
            psReceipt.setInt(2, userId);
            psReceipt.setDouble(3, totalAmount);
            psReceipt.setString(4, note);

            psReceipt.executeUpdate();

            ResultSet generatedKeys = psReceipt.getGeneratedKeys();

            int receiptId = 0;

            if (generatedKeys.next()) {
                receiptId = generatedKeys.getInt(1);
            }

            String sqlDetail = "INSERT INTO import_details(import_receipt_id, product_id, quantity, import_price, total) VALUES (?, ?, ?, ?, ?)";
            String sqlUpdateProduct = "UPDATE products SET quantity = quantity + ?, import_price = ? WHERE id = ?";
            String sqlStockLog = "INSERT INTO stock_logs(product_id, user_id, type, quantity, note) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement psUpdateProduct = conn.prepareStatement(sqlUpdateProduct);
            PreparedStatement psStockLog = conn.prepareStatement(sqlStockLog);

            for (ImportDetail d : details) {
                psDetail.setInt(1, receiptId);
                psDetail.setInt(2, d.getProductId());
                psDetail.setInt(3, d.getQuantity());
                psDetail.setDouble(4, d.getImportPrice());
                psDetail.setDouble(5, d.getTotal());
                psDetail.executeUpdate();

                psUpdateProduct.setInt(1, d.getQuantity());
                psUpdateProduct.setDouble(2, d.getImportPrice());
                psUpdateProduct.setInt(3, d.getProductId());
                psUpdateProduct.executeUpdate();

                psStockLog.setInt(1, d.getProductId());
                psStockLog.setInt(2, userId);
                psStockLog.setString(3, "IMPORT");
                psStockLog.setInt(4, d.getQuantity());
                psStockLog.setString(5, "Nhập hàng từ phiếu nhập #" + receiptId);
                psStockLog.executeUpdate();
            }

            conn.commit();

            generatedKeys.close();
            psReceipt.close();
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