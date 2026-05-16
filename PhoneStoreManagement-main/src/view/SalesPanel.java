package view;

import dao.CustomerDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import model.Customer;
import model.OrderDetail;
import model.Product;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class SalesPanel extends JPanel {

    private JTextField txtCustomerPhone;
    private JTextField txtCustomerName;
    private JTextField txtCustomerAddress;

    private JTextField txtProductSearch;
    private JTextField txtProductName;
    private JTextField txtQuantity;
    private JTextField txtPrice;
    private JTextField txtDiscount;
    private JTextField txtCustomerPay;
    private JTextField txtNote;

    private JLabel lblStock;
    private JLabel lblTotal;
    private JLabel lblFinalAmount;
    private JLabel lblChange;

    private JButton btnFindCustomer;
    private JButton btnFindProduct;
    private JButton btnAddToCart;
    private JButton btnRemove;
    private JButton btnSaveOrder;
    private JButton btnClear;

    private JTable table;
    private DefaultTableModel model;

    private CustomerDAO customerDAO;
    private ProductDAO productDAO;
    private OrderDAO orderDAO;

    private List<OrderDetail> cart;

    private DecimalFormat formatter;

    private Customer currentCustomer;
    private Product currentProduct;

    private JPopupMenu productSuggestionPopup;

    public SalesPanel() {
        customerDAO = new CustomerDAO();
        productDAO = new ProductDAO();
        orderDAO = new OrderDAO();

        cart = new ArrayList<>();
        formatter = new DecimalFormat("#,###");

        currentCustomer = null;
        currentProduct = null;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        initTopPanel();
        initTable();
        updateTotal();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("BÁN HÀNG / TẠO HÓA ĐƠN");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(new Color(245, 247, 250));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        JPanel formPanel = new JPanel(new GridLayout(5, 4, 10, 8));
        formPanel.setBackground(new Color(245, 247, 250));

        txtCustomerPhone = new JTextField();
        txtCustomerName = new JTextField();
        txtCustomerAddress = new JTextField();

        txtProductSearch = new JTextField();
        txtProductName = new JTextField();
        txtProductName.setEditable(false);

        txtQuantity = new JTextField();
        txtPrice = new JTextField();
        txtDiscount = new JTextField("0");
        txtCustomerPay = new JTextField("0");
        txtNote = new JTextField();

        lblStock = new JLabel("0");

        btnFindCustomer = new JButton("Tìm KH");
        btnFindProduct = new JButton("Tìm SP");

        productSuggestionPopup = new JPopupMenu();

        JPanel customerPhonePanel = new JPanel(new BorderLayout(5, 0));
        customerPhonePanel.setBackground(new Color(245, 247, 250));
        customerPhonePanel.add(txtCustomerPhone, BorderLayout.CENTER);
        customerPhonePanel.add(btnFindCustomer, BorderLayout.EAST);

        JPanel productSearchPanel = new JPanel(new BorderLayout(5, 0));
        productSearchPanel.setBackground(new Color(245, 247, 250));
        productSearchPanel.add(txtProductSearch, BorderLayout.CENTER);
        productSearchPanel.add(btnFindProduct, BorderLayout.EAST);

        formPanel.add(new JLabel("SĐT khách hàng:"));
        formPanel.add(customerPhonePanel);
        formPanel.add(new JLabel("Tên khách hàng:"));
        formPanel.add(txtCustomerName);

        formPanel.add(new JLabel("Địa chỉ:"));
        formPanel.add(txtCustomerAddress);
        formPanel.add(new JLabel("Tìm sản phẩm:"));
        formPanel.add(productSearchPanel);

        formPanel.add(new JLabel("Tên sản phẩm:"));
        formPanel.add(txtProductName);
        formPanel.add(new JLabel("Tồn kho:"));
        formPanel.add(lblStock);

        formPanel.add(new JLabel("Số lượng bán:"));
        formPanel.add(txtQuantity);
        formPanel.add(new JLabel("Đơn giá:"));
        formPanel.add(txtPrice);

        formPanel.add(new JLabel("Giảm giá:"));
        formPanel.add(txtDiscount);
        formPanel.add(new JLabel("Khách trả:"));
        formPanel.add(txtCustomerPay);

        JPanel notePanel = new JPanel(new BorderLayout());
        notePanel.setBackground(new Color(245, 247, 250));
        notePanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        notePanel.add(new JLabel("Ghi chú:"), BorderLayout.WEST);
        notePanel.add(txtNote, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(new Color(245, 247, 250));

        btnAddToCart = new JButton("Thêm vào giỏ");
        btnRemove = new JButton("Xóa dòng");
        btnSaveOrder = new JButton("Thanh toán");
        btnClear = new JButton("Làm mới");

        btnAddToCart.setPreferredSize(new Dimension(130, 35));
        btnRemove.setPreferredSize(new Dimension(110, 35));
        btnSaveOrder.setPreferredSize(new Dimension(130, 35));
        btnClear.setPreferredSize(new Dimension(110, 35));

        buttonPanel.add(btnAddToCart);
        buttonPanel.add(btnRemove);
        buttonPanel.add(btnSaveOrder);
        buttonPanel.add(btnClear);

        JPanel totalPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        totalPanel.setBackground(new Color(245, 247, 250));

        lblTotal = new JLabel("Tổng tiền: 0 VNĐ");
        lblFinalAmount = new JLabel("Phải trả: 0 VNĐ");
        lblChange = new JLabel("Tiền thừa: 0 VNĐ");

        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblFinalAmount.setFont(new Font("Arial", Font.BOLD, 16));
        lblChange.setFont(new Font("Arial", Font.BOLD, 16));

        lblTotal.setForeground(new Color(30, 80, 160));
        lblFinalAmount.setForeground(new Color(180, 40, 40));
        lblChange.setForeground(new Color(20, 120, 60));

        totalPanel.add(lblTotal);
        totalPanel.add(lblFinalAmount);
        totalPanel.add(lblChange);

        actionPanel.add(buttonPanel, BorderLayout.WEST);
        actionPanel.add(totalPanel, BorderLayout.EAST);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 247, 250));
        bottomPanel.add(notePanel, BorderLayout.NORTH);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        formWrapper.add(bottomPanel, BorderLayout.SOUTH);

        topPanel.add(formWrapper, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        btnFindCustomer.addActionListener(e -> findCustomer());
        btnFindProduct.addActionListener(e -> findProduct());
        btnAddToCart.addActionListener(e -> addToCart());
        btnRemove.addActionListener(e -> removeSelectedRow());
        btnSaveOrder.addActionListener(e -> saveOrder());
        btnClear.addActionListener(e -> clearAll());

        txtProductSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                showProductSuggestions();
            }

            public void removeUpdate(DocumentEvent e) {
                showProductSuggestions();
            }

            public void changedUpdate(DocumentEvent e) {
                showProductSuggestions();
            }
        });

        txtDiscount.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal();
            }
        });

        txtCustomerPay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updateTotal();
            }
        });
    }

    private void initTable() {
        String[] columns = {
                "Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"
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

    private void findCustomer() {
        String phone = txtCustomerPhone.getText().trim();

        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điện thoại khách hàng!");
            return;
        }

        Customer c = customerDAO.findByPhone(phone);

        if (c != null) {
            currentCustomer = c;

            txtCustomerName.setText(c.getName());
            txtCustomerAddress.setText(c.getAddress());

            JOptionPane.showMessageDialog(this, "Đã tìm thấy khách hàng!");
        } else {
            currentCustomer = null;

            txtCustomerName.setText("");
            txtCustomerAddress.setText("");

            JOptionPane.showMessageDialog(this, "Khách hàng chưa có. Vui lòng nhập tên và địa chỉ để tạo mới khi lưu hóa đơn.");
        }
    }

    private void findProduct() {
        String keyword = txtProductSearch.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên, mã hoặc hãng sản phẩm!");
            return;
        }

        List<Product> list = productDAO.searchProducts(keyword);

        if (list.isEmpty()) {
            currentProduct = null;
            txtProductName.setText("");
            lblStock.setText("0");
            txtPrice.setText("");

            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm phù hợp!");
            return;
        }

        Product p = list.get(0);
        selectProduct(p);
    }

    private void showProductSuggestions() {
        String keyword = txtProductSearch.getText().trim();

        productSuggestionPopup.setVisible(false);
        productSuggestionPopup.removeAll();

        if (keyword.length() < 1) {
            return;
        }

        List<Product> list = productDAO.searchProducts(keyword);

        if (list.isEmpty()) {
            return;
        }

        int count = 0;

        for (Product p : list) {
            if (count >= 8) {
                break;
            }

            String itemText = p.getCode()
                    + " - " + p.getName()
                    + " - " + p.getBrand()
                    + " - Tồn: " + p.getQuantity()
                    + " - Giá: " + formatter.format(p.getSellPrice());

            JMenuItem item = new JMenuItem(itemText);

            item.addActionListener(e -> {
                selectProduct(p);
                productSuggestionPopup.setVisible(false);
            });

            productSuggestionPopup.add(item);
            count++;
        }

        productSuggestionPopup.show(txtProductSearch, 0, txtProductSearch.getHeight());
    }

    private void selectProduct(Product p) {
        currentProduct = p;

        txtProductSearch.setText(p.getCode() + " - " + p.getName());
        txtProductName.setText(p.getName());
        lblStock.setText(String.valueOf(p.getQuantity()));
        txtPrice.setText(String.valueOf((long) p.getSellPrice()));
    }

    private void addToCart() {
        if (currentProduct == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng tìm và chọn sản phẩm trước!");
            return;
        }

        int quantity;
        double price;

        try {
            quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng phải lớn hơn 0!");
                return;
            }

            if (quantity > currentProduct.getQuantity()) {
                JOptionPane.showMessageDialog(this, "Số lượng bán không được vượt quá tồn kho!");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
            return;
        }

        try {
            price = parseMoney(txtPrice.getText().trim());

            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Đơn giá phải lớn hơn 0!");
                return;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Đơn giá không hợp lệ!");
            return;
        }

        for (OrderDetail item : cart) {
            if (item.getProductId() == currentProduct.getId()) {
                int newQuantity = item.getQuantity() + quantity;

                if (newQuantity > currentProduct.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Tổng số lượng trong giỏ vượt quá tồn kho!");
                    return;
                }

                item.setQuantity(newQuantity);
                item.setPrice(price);
                item.setTotal(newQuantity * price);

                reloadCartTable();
                txtQuantity.setText("");
                updateTotal();
                return;
            }
        }

        double total = quantity * price;

        OrderDetail detail = new OrderDetail(
                currentProduct.getId(),
                currentProduct.getCode(),
                currentProduct.getName(),
                quantity,
                price,
                total
        );

        cart.add(detail);

        model.addRow(new Object[]{
                currentProduct.getCode(),
                currentProduct.getName(),
                quantity,
                formatter.format(price),
                formatter.format(total)
        });

        txtQuantity.setText("");
        updateTotal();
    }

    private void reloadCartTable() {
        model.setRowCount(0);

        for (OrderDetail d : cart) {
            model.addRow(new Object[]{
                    d.getProductCode(),
                    d.getProductName(),
                    d.getQuantity(),
                    formatter.format(d.getPrice()),
                    formatter.format(d.getTotal())
            });
        }
    }

    private void removeSelectedRow() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!");
            return;
        }

        cart.remove(row);
        model.removeRow(row);
        updateTotal();
    }

    private void saveOrder() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng chưa có sản phẩm!");
            return;
        }

        int customerId = getCustomerIdForOrder();

        if (customerId == 0) {
            return;
        }

        int userId = utils.Session.getCurrentUserId();
        double totalAmount = calculateTotal();
        double discount = getDiscount();
        double finalAmount = totalAmount - discount;

        if (finalAmount < 0) {
            JOptionPane.showMessageDialog(this, "Giảm giá không được lớn hơn tổng tiền!");
            return;
        }

        String note = txtNote.getText().trim();

        boolean result = orderDAO.saveOrder(customerId, userId, totalAmount, discount, finalAmount, note, cart);

        if (result) {
            JOptionPane.showMessageDialog(this, "Lưu hóa đơn thành công! Tồn kho đã được cập nhật.");
            clearAll();
        } else {
            JOptionPane.showMessageDialog(this, "Lưu hóa đơn thất bại! Có thể sản phẩm không đủ tồn kho.");
        }
    }

    private int getCustomerIdForOrder() {
        String phone = txtCustomerPhone.getText().trim();
        String name = txtCustomerName.getText().trim();
        String address = txtCustomerAddress.getText().trim();

        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điện thoại khách hàng!");
            return 0;
        }

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng!");
            return 0;
        }

        Customer existingCustomer = customerDAO.findByPhone(phone);

        if (existingCustomer != null) {
            return existingCustomer.getId();
        }

        Customer newCustomer = new Customer();
        newCustomer.setName(name);
        newCustomer.setPhone(phone);
        newCustomer.setAddress(address);
        newCustomer.setEmail("");

        int newId = customerDAO.addCustomerReturnId(newCustomer);

        if (newId == 0) {
            JOptionPane.showMessageDialog(this, "Không thể tạo khách hàng mới!");
        }

        return newId;
    }

    private double calculateTotal() {
        double total = 0;

        for (OrderDetail d : cart) {
            total += d.getTotal();
        }

        return total;
    }

    private double getDiscount() {
        try {
            return parseMoney(txtDiscount.getText().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private double getCustomerPay() {
        try {
            return parseMoney(txtCustomerPay.getText().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateTotal() {
        double total = calculateTotal();
        double discount = getDiscount();
        double finalAmount = total - discount;

        if (finalAmount < 0) {
            finalAmount = 0;
        }

        double customerPay = getCustomerPay();
        double change = customerPay - finalAmount;

        if (change < 0) {
            change = 0;
        }

        lblTotal.setText("Tổng tiền: " + formatter.format(total) + " VNĐ");
        lblFinalAmount.setText("Phải trả: " + formatter.format(finalAmount) + " VNĐ");
        lblChange.setText("Tiền thừa: " + formatter.format(change) + " VNĐ");
    }

    private double parseMoney(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }

        value = value.replace(",", "");
        return Double.parseDouble(value);
    }

    private void clearAll() {
        cart.clear();
        model.setRowCount(0);

        txtCustomerPhone.setText("");
        txtCustomerName.setText("");
        txtCustomerAddress.setText("");

        txtProductSearch.setText("");
        txtProductName.setText("");
        txtQuantity.setText("");
        txtPrice.setText("");
        lblStock.setText("0");

        txtDiscount.setText("0");
        txtCustomerPay.setText("0");
        txtNote.setText("");

        currentCustomer = null;
        currentProduct = null;

        updateTotal();
    }
}