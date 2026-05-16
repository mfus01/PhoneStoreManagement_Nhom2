package dao;

import model.Product;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();

        String sql = "SELECT * FROM products WHERE status = 'ACTIVE' ORDER BY id DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Product p = mapResultSetToProduct(rs);
                list.add(p);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> list = new ArrayList<>();

        String sql = "SELECT * FROM products "
                + "WHERE status = 'ACTIVE' "
                + "AND (code LIKE ? OR name LIKE ? OR brand LIKE ? OR color LIKE ? OR ram LIKE ? OR storage LIKE ?) "
                + "ORDER BY id DESC";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            String key = "%" + keyword + "%";

            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            ps.setString(5, key);
            ps.setString(6, key);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Product p = mapResultSetToProduct(rs);
                list.add(p);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public Product findByCode(String code) {
        String sql = "SELECT * FROM products WHERE code = ? AND status = 'ACTIVE' LIMIT 1";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, code);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Product p = mapResultSetToProduct(rs);

                rs.close();
                ps.close();
                conn.close();

                return p;
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addProduct(Product p) {
        String sql = "INSERT INTO products(code, name, category_id, brand, ram, storage, color, import_price, sell_price, quantity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, p.getCode());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getCategoryId());
            ps.setString(4, p.getBrand());
            ps.setString(5, p.getRam());
            ps.setString(6, p.getStorage());
            ps.setString(7, p.getColor());
            ps.setDouble(8, p.getImportPrice());
            ps.setDouble(9, p.getSellPrice());
            ps.setInt(10, p.getQuantity());
            ps.setString(11, "ACTIVE");

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProduct(Product p) {
        String sql = "UPDATE products SET code = ?, name = ?, category_id = ?, brand = ?, ram = ?, storage = ?, color = ?, "
                + "import_price = ?, sell_price = ?, quantity = ?, status = ? WHERE id = ?";

        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, p.getCode());
            ps.setString(2, p.getName());
            ps.setInt(3, p.getCategoryId());
            ps.setString(4, p.getBrand());
            ps.setString(5, p.getRam());
            ps.setString(6, p.getStorage());
            ps.setString(7, p.getColor());
            ps.setDouble(8, p.getImportPrice());
            ps.setDouble(9, p.getSellPrice());
            ps.setInt(10, p.getQuantity());
            ps.setString(11, p.getStatus());
            ps.setInt(12, p.getId());

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteProduct(int id) {
        String sql = "UPDATE products SET status = 'INACTIVE' WHERE id = ?";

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

    private Product mapResultSetToProduct(ResultSet rs) {
        Product p = new Product();

        try {
            p.setId(rs.getInt("id"));
            p.setCode(rs.getString("code"));
            p.setName(rs.getString("name"));
            p.setCategoryId(rs.getInt("category_id"));
            p.setBrand(rs.getString("brand"));
            p.setRam(rs.getString("ram"));
            p.setStorage(rs.getString("storage"));
            p.setColor(rs.getString("color"));
            p.setImportPrice(rs.getDouble("import_price"));
            p.setSellPrice(rs.getDouble("sell_price"));
            p.setQuantity(rs.getInt("quantity"));
            p.setStatus(rs.getString("status"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return p;
    }
}