package view;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EmployeePanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private UserDAO userDAO;

    private JTextField txtId;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtFullName;
    private JTextField txtPhone;
    private JTextField txtEmail;
    private JComboBox<String> cboRole;
    private JComboBox<String> cboStatus;
    private JTextField txtSearch;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JButton btnSearch;
    private JButton btnReload;

    public EmployeePanel() {
        userDAO = new UserDAO();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        initTopPanel();
        initTable();

        loadUsers();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("QUẢN LÝ NHÂN VIÊN");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(new Color(245, 247, 250));
        formWrapper.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 8));
        formPanel.setBackground(new Color(245, 247, 250));

        txtId = new JTextField();
        txtId.setEditable(false);

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        txtFullName = new JTextField();
        txtPhone = new JTextField();
        txtEmail = new JTextField();

        cboRole = new JComboBox<>();
        cboRole.addItem("Admin");
        cboRole.addItem("NhanVienBanHang");
        cboRole.addItem("NhanVienKho");

        cboStatus = new JComboBox<>();
        cboStatus.addItem("ACTIVE");
        cboStatus.addItem("INACTIVE");

        formPanel.add(new JLabel("ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Username:"));
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(txtPassword);
        formPanel.add(new JLabel("Họ tên:"));
        formPanel.add(txtFullName);

        formPanel.add(new JLabel("Số điện thoại:"));
        formPanel.add(txtPhone);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Quyền:"));
        formPanel.add(cboRole);
        formPanel.add(new JLabel("Trạng thái:"));
        formPanel.add(cboStatus);

        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(new Color(245, 247, 250));

        btnAdd = new JButton("Thêm");
        btnUpdate = new JButton("Sửa");
        btnDelete = new JButton("Khóa");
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

        btnAdd.addActionListener(e -> addUser());
        btnUpdate.addActionListener(e -> updateUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchUser());
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            loadUsers();
        });
    }

    private void initTable() {
        String[] columns = {
                "ID", "Username", "Họ tên", "Số điện thoại", "Email", "Quyền", "Trạng thái"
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
                txtUsername.setText(model.getValueAt(row, 1).toString());
                txtPassword.setText("");
                txtFullName.setText(model.getValueAt(row, 2).toString());
                txtPhone.setText(model.getValueAt(row, 3).toString());
                txtEmail.setText(model.getValueAt(row, 4).toString());
                cboRole.setSelectedItem(model.getValueAt(row, 5).toString());
                cboStatus.setSelectedItem(model.getValueAt(row, 6).toString());
            }
        });
    }

    private void loadUsers() {
        model.setRowCount(0);

        List<User> list = userDAO.getAllUsers();

        for (User u : list) {
            model.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getFullName(),
                    u.getPhone(),
                    u.getEmail(),
                    u.getRoleName(),
                    u.getStatus()
            });
        }
    }

    private void searchUser() {
        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadUsers();
            return;
        }

        model.setRowCount(0);

        List<User> list = userDAO.searchUsers(keyword);

        for (User u : list) {
            model.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getFullName(),
                    u.getPhone(),
                    u.getEmail(),
                    u.getRoleName(),
                    u.getStatus()
            });
        }
    }

    private void addUser() {
        if (!validateFormForAdd()) {
            return;
        }

        User u = getUserFromForm();
        u.setStatus(cboStatus.getSelectedItem().toString());

        boolean result = userDAO.addUser(u);

        if (result) {
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!");
            loadUsers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Thêm nhân viên thất bại! Có thể username đã tồn tại.");
        }
    }

    private void updateUser() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần sửa!");
            return;
        }

        if (!validateFormForUpdate()) {
            return;
        }

        User u = getUserFromForm();
        u.setId(Integer.parseInt(txtId.getText().trim()));
        u.setStatus(cboStatus.getSelectedItem().toString());

        boolean result = userDAO.updateUser(u);

        if (result) {
            JOptionPane.showMessageDialog(this, "Cập nhật nhân viên thành công!");
            loadUsers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật nhân viên thất bại!");
        }
    }

    private void deleteUser() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần khóa!");
            return;
        }

        int id = Integer.parseInt(txtId.getText().trim());

        if (id == 1) {
            JOptionPane.showMessageDialog(this, "Không nên khóa tài khoản admin mặc định!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn khóa nhân viên này không?",
                "Xác nhận khóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean result = userDAO.deleteUser(id);

            if (result) {
                JOptionPane.showMessageDialog(this, "Khóa nhân viên thành công!");
                loadUsers();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Khóa nhân viên thất bại!");
            }
        }
    }

    private User getUserFromForm() {
        User u = new User();

        u.setUsername(txtUsername.getText().trim());
        u.setPassword(new String(txtPassword.getPassword()).trim());
        u.setFullName(txtFullName.getText().trim());
        u.setPhone(txtPhone.getText().trim());
        u.setEmail(txtEmail.getText().trim());
        u.setRoleId(getRoleId(cboRole.getSelectedItem().toString()));
        u.setRoleName(cboRole.getSelectedItem().toString());

        return u;
    }

    private boolean validateFormForAdd() {
        if (txtUsername.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập username!");
            return false;
        }

        if (new String(txtPassword.getPassword()).trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập password!");
            return false;
        }

        if (txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên nhân viên!");
            return false;
        }

        return true;
    }

    private boolean validateFormForUpdate() {
        if (txtUsername.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập username!");
            return false;
        }

        if (txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên nhân viên!");
            return false;
        }

        return true;
    }

    private int getRoleId(String roleName) {
        if (roleName.equals("Admin")) {
            return 1;
        }

        if (roleName.equals("NhanVienBanHang")) {
            return 2;
        }

        if (roleName.equals("NhanVienKho")) {
            return 3;
        }

        return 2;
    }

    private void clearForm() {
        txtId.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtSearch.setText("");
        cboRole.setSelectedIndex(0);
        cboStatus.setSelectedIndex(0);
        table.clearSelection();
    }
}