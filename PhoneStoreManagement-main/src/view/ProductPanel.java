package view;

import dao.ProductDAO;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

public class ProductPanel extends JPanel {

    private JTable table;
    private JLabel lblImage;
    private DefaultTableModel model;
    private ProductDAO productDAO;
    private DecimalFormat formatter;

    private JTextField txtId;
    private JTextField txtCode;
    private JTextField txtName;
    private JComboBox<String> cboCategory;
    private JTextField txtBrand;
    private JTextField txtRam;
    private JTextField txtStorage;
    private JTextField txtColor;
    private JTextField txtImportPrice;
    private JTextField txtSellPrice;
    private JTextField txtQuantity;
    private JTextField txtSearch;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnSearch;
    private JButton btnReload;

    public ProductPanel() {
        productDAO = new ProductDAO();
        formatter = new DecimalFormat("#,###");

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        initTopPanel();
        initTable();

        loadProducts();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("QUẢN LÝ HÀNG HÓA / SẢN PHẨM");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout());
        lblImage = new JLabel();

lblImage.setPreferredSize(new Dimension(180, 180));

lblImage.setHorizontalAlignment(SwingConstants.CENTER);

lblImage.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        formWrapper.setBackground(new Color(245, 247, 250));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 8));
        formPanel.setBackground(new Color(245, 247, 250));

        txtId = new JTextField();
        txtId.setEditable(false);

        txtCode = new JTextField();
        txtName = new JTextField();

        cboCategory = new JComboBox<>();
        cboCategory.addItem("Điện thoại");
        cboCategory.addItem("Phụ kiện");
        cboCategory.addItem("Máy tính bảng");
        cboCategory.addItem("Đồng hồ thông minh");

        txtBrand = new JTextField();
        txtRam = new JTextField();
        txtStorage = new JTextField();
        txtColor = new JTextField();
        txtImportPrice = new JTextField();
        txtSellPrice = new JTextField();
        txtQuantity = new JTextField();

        formPanel.add(new JLabel("ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Mã SP:"));
        formPanel.add(txtCode);

        formPanel.add(new JLabel("Tên SP:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Loại hàng:"));
        formPanel.add(cboCategory);

        formPanel.add(new JLabel("Hãng:"));
        formPanel.add(txtBrand);
        formPanel.add(new JLabel("RAM:"));
        formPanel.add(txtRam);

        formPanel.add(new JLabel("Bộ nhớ:"));
        formPanel.add(txtStorage);
        formPanel.add(new JLabel("Màu:"));
        formPanel.add(txtColor);

        JPanel pricePanel = new JPanel(new GridLayout(1, 6, 10, 8));
        pricePanel.setBackground(new Color(245, 247, 250));

        pricePanel.add(new JLabel("Giá nhập:"));
        pricePanel.add(txtImportPrice);
        pricePanel.add(new JLabel("Giá bán:"));
        pricePanel.add(txtSellPrice);
        pricePanel.add(new JLabel("Số lượng:"));
        pricePanel.add(txtQuantity);

        JPanel buttonSearchPanel = new JPanel(new BorderLayout());
        buttonSearchPanel.setBackground(new Color(245, 247, 250));
        buttonSearchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(new Color(245, 247, 250));

        btnAdd = new JButton("Thêm");
        btnUpdate = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnClear = new JButton("Làm mới");

        btnAdd.setPreferredSize(new Dimension(100, 35));
        btnUpdate.setPreferredSize(new Dimension(100, 35));
        btnDelete.setPreferredSize(new Dimension(100, 35));
        btnClear.setPreferredSize(new Dimension(100, 35));

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(new Color(245, 247, 250));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(250, 35));

        btnSearch = new JButton("Tìm kiếm");
        btnReload = new JButton("Tải lại");

        searchPanel.add(new JLabel("Tìm:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReload);

        buttonSearchPanel.add(buttonPanel, BorderLayout.WEST);
        buttonSearchPanel.add(searchPanel, BorderLayout.EAST);

        JPanel formContent = new JPanel(new BorderLayout());
        formContent.setBackground(new Color(245, 247, 250));
        formContent.add(formPanel, BorderLayout.NORTH);
        formContent.add(pricePanel, BorderLayout.CENTER);
        formContent.add(buttonSearchPanel, BorderLayout.SOUTH);

        formWrapper.add(formContent, BorderLayout.CENTER);

formWrapper.add(lblImage, BorderLayout.EAST);

topPanel.add(formWrapper, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchProduct());
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            loadProducts();
        });
    }

    private void initTable() {
        String[] columns = {
                "ID", "Mã SP", "Tên sản phẩm", "Loại", "Hãng", "RAM", "Bộ nhớ",
                "Màu", "Giá nhập", "Giá bán", "Tồn kho", "Trạng thái"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        add(scrollPane, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();

            if (row >= 0) {
                txtId.setText(model.getValueAt(row, 0).toString());
                txtCode.setText(model.getValueAt(row, 1).toString());
                txtName.setText(model.getValueAt(row, 2).toString());
                cboCategory.setSelectedItem(model.getValueAt(row, 3).toString());
                txtBrand.setText(model.getValueAt(row, 4).toString());
                txtRam.setText(model.getValueAt(row, 5).toString());
                txtStorage.setText(model.getValueAt(row, 6).toString());
                txtColor.setText(model.getValueAt(row, 7).toString());
                txtImportPrice.setText(model.getValueAt(row, 8).toString().replace(",", ""));
                txtSellPrice.setText(model.getValueAt(row, 9).toString().replace(",", ""));
                txtQuantity.setText(model.getValueAt(row, 10).toString());
                String code = model.getValueAt(row, 1).toString();

showImageByCode(code);
            }
        });
    }

    private void loadProducts() {
        model.setRowCount(0);

        List<Product> list = productDAO.getAllProducts();

        for (Product p : list) {
            model.addRow(new Object[]{
                    p.getId(),
                    p.getCode(),
                    p.getName(),
                    getCategoryName(p.getCategoryId()),
                    p.getBrand(),
                    p.getRam(),
                    p.getStorage(),
                    p.getColor(),
                    formatter.format(p.getImportPrice()),
                    formatter.format(p.getSellPrice()),
                    p.getQuantity(),
                    p.getStatus()
            });
        }
    }

    private void searchProduct() {
        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadProducts();
            return;
        }

        model.setRowCount(0);

        List<Product> list = productDAO.searchProducts(keyword);

        for (Product p : list) {
            model.addRow(new Object[]{
                    p.getId(),
                    p.getCode(),
                    p.getName(),
                    getCategoryName(p.getCategoryId()),
                    p.getBrand(),
                    p.getRam(),
                    p.getStorage(),
                    p.getColor(),
                    formatter.format(p.getImportPrice()),
                    formatter.format(p.getSellPrice()),
                    p.getQuantity(),
                    p.getStatus()
            });
        }
    }

    private void addProduct() {
        if (!validateForm()) {
            return;
        }

        Product p = getProductFromForm();

        boolean result = productDAO.addProduct(p);

        if (result) {
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            loadProducts();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thất bại! Có thể mã sản phẩm đã tồn tại.");
        }
    }

    private void updateProduct() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }

        if (!validateForm()) {
            return;
        }

        Product p = getProductFromForm();
        p.setId(Integer.parseInt(txtId.getText().trim()));
        p.setStatus("ACTIVE");

        boolean result = productDAO.updateProduct(p);

        if (result) {
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
            loadProducts();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thất bại!");
        }
    }

    private void deleteProduct() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa sản phẩm này không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(txtId.getText().trim());

            boolean result = productDAO.deleteProduct(id);

            if (result) {
                JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!");
                loadProducts();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa sản phẩm thất bại!");
            }
        }
    }

    private Product getProductFromForm() {
        Product p = new Product();

        p.setCode(txtCode.getText().trim());
        p.setName(txtName.getText().trim());
        p.setCategoryId(getCategoryId(cboCategory.getSelectedItem().toString()));
        p.setBrand(txtBrand.getText().trim());
        p.setRam(txtRam.getText().trim());
        p.setStorage(txtStorage.getText().trim());
        p.setColor(txtColor.getText().trim());
        p.setImportPrice(parseMoney(txtImportPrice.getText().trim()));
        p.setSellPrice(parseMoney(txtSellPrice.getText().trim()));
        p.setQuantity(Integer.parseInt(txtQuantity.getText().trim()));

        return p;
    }

    private boolean validateForm() {
        if (txtCode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã sản phẩm!");
            return false;
        }

        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên sản phẩm!");
            return false;
        }

        if (txtBrand.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập hãng sản phẩm!");
            return false;
        }

        try {
            parseMoney(txtImportPrice.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Giá nhập không hợp lệ!");
            return false;
        }

        try {
            parseMoney(txtSellPrice.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Giá bán không hợp lệ!");
            return false;
        }

        try {
            int quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (quantity < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng không được âm!");
                return false;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
            return false;
        }

        return true;
    }

    private double parseMoney(String value) {
        value = value.replace(",", "");
        return Double.parseDouble(value);
    }

    private int getCategoryId(String categoryName) {
        if (categoryName.equals("Điện thoại")) {
            return 1;
        }

        if (categoryName.equals("Phụ kiện")) {
            return 2;
        }

        if (categoryName.equals("Máy tính bảng")) {
            return 3;
        }

        if (categoryName.equals("Đồng hồ thông minh")) {
            return 4;
        }

        return 1;
    }

    private String getCategoryName(int categoryId) {
        if (categoryId == 1) {
            return "Điện thoại";
        }

        if (categoryId == 2) {
            return "Phụ kiện";
        }

        if (categoryId == 3) {
            return "Máy tính bảng";
        }

        if (categoryId == 4) {
            return "Đồng hồ thông minh";
        }

        return "Khác";
    }

    private void clearForm() {
        txtId.setText("");
        txtCode.setText("");
        txtName.setText("");
        cboCategory.setSelectedIndex(0);
        txtBrand.setText("");
        txtRam.setText("");
        txtStorage.setText("");
        txtColor.setText("");
        txtImportPrice.setText("");
        txtSellPrice.setText("");
        txtQuantity.setText("");
        txtSearch.setText("");
        table.clearSelection();
    }
    private void showImageByCode(String code) {

    try {

        String imageName = "";

        switch (code) {

            case "IP15PM256":
                imageName = "iphone15pm.jpg";
                break;

            case "IP14PM128":
                imageName = "iphone14pm.jpg";
                break;

            case "SS24U256":
                imageName = "s24ultra.jpg";
                break;

            case "OPPOR11":
                imageName = "opporeno11.jpg";
                break;

            case "XM14T":
                imageName = "xiaomi14t.jpg";
                break;

            case "AIRPODS2":
                imageName = "airpods2.jpg";
                break;

            case "CHARGER20W":
                imageName = "charger20w.jpg";
                break;

            case "IP16PM256":
                imageName = "iphone16pm.jpg";
                break;
        }

        ImageIcon icon = new ImageIcon(
                getClass().getResource("/product_images/" + imageName)
        );

        Image img = icon.getImage().getScaledInstance(
                180,
                180,
                Image.SCALE_SMOOTH
        );

        lblImage.setIcon(new ImageIcon(img));

    } catch (Exception e) {

        lblImage.setIcon(null);
    }
}
}