package view;

import dao.CustomerDAO;
import model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private CustomerDAO customerDAO;

    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtAddress;
    private JTextField txtEmail;
    private JTextField txtSearch;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnSearch;
    private JButton btnReload;

    public CustomerPanel() {
        customerDAO = new CustomerDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        initTopPanel();
        initTable();

        loadCustomers();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("QUẢN LÝ KHÁCH HÀNG");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(new Color(245, 247, 250));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 8));
        formPanel.setBackground(new Color(245, 247, 250));

        txtId = new JTextField();
        txtId.setEditable(false);

        txtName = new JTextField();
        txtPhone = new JTextField();
        txtAddress = new JTextField();
        txtEmail = new JTextField();

        formPanel.add(new JLabel("ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Tên khách hàng:"));
        formPanel.add(txtName);

        formPanel.add(new JLabel("Số điện thoại:"));
        formPanel.add(txtPhone);
        formPanel.add(new JLabel("Địa chỉ:"));
        formPanel.add(txtAddress);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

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

        actionPanel.add(buttonPanel, BorderLayout.WEST);
        actionPanel.add(searchPanel, BorderLayout.EAST);

        formWrapper.add(formPanel, BorderLayout.CENTER);
        formWrapper.add(actionPanel, BorderLayout.SOUTH);

        topPanel.add(formWrapper, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchCustomer());
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            loadCustomers();
        });
    }

    private void initTable() {
        String[] columns = {
                "ID", "Tên khách hàng", "Số điện thoại", "Địa chỉ", "Email"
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
                txtName.setText(model.getValueAt(row, 1).toString());
                txtPhone.setText(model.getValueAt(row, 2).toString());
                txtAddress.setText(model.getValueAt(row, 3).toString());
                txtEmail.setText(model.getValueAt(row, 4).toString());
            }
        });
    }

    private void loadCustomers() {
        model.setRowCount(0);

        List<Customer> list = customerDAO.getAllCustomers();

        for (Customer c : list) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getAddress(),
                    c.getEmail()
            });
        }
    }

    private void searchCustomer() {
        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        model.setRowCount(0);

        List<Customer> list = customerDAO.searchCustomers(keyword);

        for (Customer c : list) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone(),
                    c.getAddress(),
                    c.getEmail()
            });
        }
    }

    private void addCustomer() {
        if (!validateForm()) {
            return;
        }

        Customer c = getCustomerFromForm();

        boolean result = customerDAO.addCustomer(c);

        if (result) {
            JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");
            loadCustomers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm khách hàng thất bại!");
        }
    }

    private void updateCustomer() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần sửa!");
            return;
        }

        if (!validateForm()) {
            return;
        }

        Customer c = getCustomerFromForm();
        c.setId(Integer.parseInt(txtId.getText().trim()));

        boolean result = customerDAO.updateCustomer(c);

        if (result) {
            JOptionPane.showMessageDialog(this, "Cập nhật khách hàng thành công!");
            loadCustomers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật khách hàng thất bại!");
        }
    }

    private void deleteCustomer() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa khách hàng này không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            int id = Integer.parseInt(txtId.getText().trim());

            boolean result = customerDAO.deleteCustomer(id);

            if (result) {
                JOptionPane.showMessageDialog(this, "Xóa khách hàng thành công!");
                loadCustomers();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa khách hàng thất bại!");
            }
        }
    }

    private Customer getCustomerFromForm() {
        Customer c = new Customer();

        c.setName(txtName.getText().trim());
        c.setPhone(txtPhone.getText().trim());
        c.setAddress(txtAddress.getText().trim());
        c.setEmail(txtEmail.getText().trim());

        return c;
    }

    private boolean validateForm() {
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng!");
            return false;
        }

        if (txtPhone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số điện thoại!");
            return false;
        }

        return true;
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        txtEmail.setText("");
        txtSearch.setText("");
        table.clearSelection();
    }
}