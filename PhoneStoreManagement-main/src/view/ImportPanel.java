package view;

import dao.ImportDAO;
import dao.ProductDAO;
import dao.SupplierDAO;
import model.ImportDetail;
import model.Product;
import model.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ImportPanel extends JPanel {

    private JComboBox<String> cboSupplier;
    private JComboBox<String> cboProduct;
    private JTextField txtQuantity;
    private JTextField txtImportPrice;
    private JTextField txtNote;
    private JLabel lblTotal;

    private JButton btnAddToImport;
    private JButton btnRemove;
    private JButton btnSave;
    private JButton btnClear;

    private JTable table;
    private DefaultTableModel model;

    private SupplierDAO supplierDAO;
    private ProductDAO productDAO;
    private ImportDAO importDAO;

    private List<Supplier> suppliers;
    private List<Product> products;
    private List<ImportDetail> importDetails;

    private DecimalFormat formatter;

    public ImportPanel() {
        supplierDAO = new SupplierDAO();
        productDAO = new ProductDAO();
        importDAO = new ImportDAO();

        suppliers = new ArrayList<>();
        products = new ArrayList<>();
        importDetails = new ArrayList<>();

        formatter = new DecimalFormat("#,###");

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        initTopPanel();
        initTable();

        loadSuppliers();
        loadProducts();
        updateTotal();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("NHẬP HÀNG VÀ CẬP NHẬT KHO");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(new Color(245, 247, 250));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 8));
        formPanel.setBackground(new Color(245, 247, 250));

        cboSupplier = new JComboBox<>();
        cboProduct = new JComboBox<>();
        txtQuantity = new JTextField();
        txtImportPrice = new JTextField();
        txtNote = new JTextField();

        formPanel.add(new JLabel("Nhà cung cấp:"));
        formPanel.add(cboSupplier);
        formPanel.add(new JLabel("Sản phẩm:"));
        formPanel.add(cboProduct);

        formPanel.add(new JLabel("Số lượng nhập:"));
        formPanel.add(txtQuantity);
        formPanel.add(new JLabel("Giá nhập:"));
        formPanel.add(txtImportPrice);

        formPanel.add(new JLabel("Ghi chú:"));
        formPanel.add(txtNote);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(new Color(245, 247, 250));

        btnAddToImport = new JButton("Thêm vào phiếu");
        btnRemove = new JButton("Xóa dòng");
        btnSave = new JButton("Lưu phiếu nhập");
        btnClear = new JButton("Làm mới");

        btnAddToImport.setPreferredSize(new Dimension(140, 35));
        btnRemove.setPreferredSize(new Dimension(110, 35));
        btnSave.setPreferredSize(new Dimension(140, 35));
        btnClear.setPreferredSize(new Dimension(110, 35));

        buttonPanel.add(btnAddToImport);
        buttonPanel.add(btnRemove);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnClear);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        totalPanel.setBackground(new Color(245, 247, 250));

        lblTotal = new JLabel("Tổng tiền: 0");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotal.setForeground(new Color(180, 40, 40));

        totalPanel.add(lblTotal);

        actionPanel.add(buttonPanel, BorderLayout.WEST);
        actionPanel.add(totalPanel, BorderLayout.EAST);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        formWrapper.add(actionPanel, BorderLayout.SOUTH);

        topPanel.add(formWrapper, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        btnAddToImport.addActionListener(e -> addToImport());
        btnRemove.addActionListener(e -> removeSelectedRow());
        btnSave.addActionListener(e -> saveImportReceipt());
        btnClear.addActionListener(e -> clearAll());
    }

    private void initTable() {
        String[] columns = {
                "Mã SP", "Tên sản phẩm", "Số lượng", "Giá nhập", "Thành tiền"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadSuppliers() {
        cboSupplier.removeAllItems();
        suppliers = supplierDAO.getAllSuppliers();

        for (Supplier s : suppliers) {
            cboSupplier.addItem(s.getId() + " - " + s.getName());
        }
    }

    private void loadProducts() {
        cboProduct.removeAllItems();
        products = productDAO.getAllProducts();

        for (Product p : products) {
            cboProduct.addItem(p.getId() + " - " + p.getName());
        }
    }

    private void addToImport() {
        if (cboProduct.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!");
            return;
        }

        int productIndex = cboProduct.getSelectedIndex();
        Product selectedProduct = products.get(productIndex);

        int quantity;
        double price;

        try {
            quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0!");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
            return;
        }

        try {
            price = parseMoney(txtImportPrice.getText().trim());

            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Giá nhập phải lớn hơn 0!");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Giá nhập không hợp lệ!");
            return;
        }

        double total = quantity * price;

        ImportDetail detail = new ImportDetail(
                selectedProduct.getId(),
                selectedProduct.getName(),
                quantity,
                price,
                total
        );

        importDetails.add(detail);

        model.addRow(new Object[]{
                selectedProduct.getCode(),
                selectedProduct.getName(),
                quantity,
                formatter.format(price),
                formatter.format(total)
        });

        txtQuantity.setText("");
        txtImportPrice.setText("");
        updateTotal();
    }

    private void removeSelectedRow() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!");
            return;
        }

        importDetails.remove(row);
        model.removeRow(row);
        updateTotal();
    }

    private void saveImportReceipt() {
        if (cboSupplier.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhà cung cấp!");
            return;
        }

        if (importDetails.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phiếu nhập chưa có sản phẩm!");
            return;
        }

        int supplierIndex = cboSupplier.getSelectedIndex();
        int supplierId = suppliers.get(supplierIndex).getId();

        int userId = utils.Session.getCurrentUserId();
        double totalAmount = calculateTotal();
        String note = txtNote.getText().trim();

        boolean result = importDAO.saveImportReceipt(supplierId, userId, totalAmount, note, importDetails);

        if (result) {
            JOptionPane.showMessageDialog(this, "Lưu phiếu nhập thành công! Số lượng tồn kho đã được cập nhật.");
            clearAll();
            loadProducts();
        } else {
            JOptionPane.showMessageDialog(this, "Lưu phiếu nhập thất bại!");
        }
    }

    private double calculateTotal() {
        double total = 0;

        for (ImportDetail d : importDetails) {
            total += d.getTotal();
        }

        return total;
    }

    private void updateTotal() {
        lblTotal.setText("Tổng tiền: " + formatter.format(calculateTotal()) + " VNĐ");
    }

    private double parseMoney(String value) {
        value = value.replace(",", "");
        return Double.parseDouble(value);
    }

    private void clearAll() {
        importDetails.clear();
        model.setRowCount(0);
        txtQuantity.setText("");
        txtImportPrice.setText("");
        txtNote.setText("");
        updateTotal();

        if (cboSupplier.getItemCount() > 0) {
            cboSupplier.setSelectedIndex(0);
        }

        if (cboProduct.getItemCount() > 0) {
            cboProduct.setSelectedIndex(0);
        }
    }
}