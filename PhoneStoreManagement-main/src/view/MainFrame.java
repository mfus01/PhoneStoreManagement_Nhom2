package view;

import utils.Session;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JPanel menuPanel;
    private JPanel contentPanel;

    private JButton btnSell;
    private JButton btnImport;
    private JButton btnProduct;
    private JButton btnCustomer;
    private JButton btnSupplier;
    private JButton btnEmployee;
    private JButton btnReport;
    private JButton btnLogout;

    public MainFrame() {
        setTitle("Hệ thống quản lý cửa hàng điện thoại");
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initMenu();
        initContent();
        applyPermission();

        openDefaultPanel();
    }

    private void initMenu() {
        menuPanel = new JPanel();
        menuPanel.setLayout(new GridLayout(11, 1, 0, 8));
        menuPanel.setBackground(new Color(30, 80, 160));
        menuPanel.setPreferredSize(new Dimension(240, 700));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel logo = new JLabel("PHONE STORE", SwingConstants.CENTER);
        logo.setFont(new Font("Arial", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);

        JLabel userInfo = new JLabel(
                "<html><center>"
                        + Session.getCurrentFullName()
                        + "<br/>"
                        + Session.getCurrentRoleName()
                        + "</center></html>",
                SwingConstants.CENTER
        );
        userInfo.setFont(new Font("Arial", Font.PLAIN, 13));
        userInfo.setForeground(Color.WHITE);

        btnSell = createMenuButton("Bán hàng", "/icons/cart.png");

btnImport = createMenuButton("Nhập hàng", "/icons/import.png");

btnProduct = createMenuButton("Hàng hóa", "/icons/product.png");

btnCustomer = createMenuButton("Khách hàng", "/icons/customer.png");

btnSupplier = createMenuButton("Nhà cung cấp", "/icons/supplier.png");

btnEmployee = createMenuButton("Nhân viên", "/icons/employee.png");

btnReport = createMenuButton("Thống kê", "/icons/report.png");

btnLogout = createMenuButton("Đăng xuất", "/icons/logout.png");

        btnSell.addActionListener(e -> showPanel(new SalesPanel()));
        btnImport.addActionListener(e -> showPanel(new ImportPanel()));
        btnProduct.addActionListener(e -> showPanel(new ProductPanel()));
        btnCustomer.addActionListener(e -> showPanel(new CustomerPanel()));
        btnSupplier.addActionListener(e -> showPanel(new SupplierPanel()));
        btnEmployee.addActionListener(e -> showPanel(new EmployeePanel()));
        btnReport.addActionListener(e -> showPanel(new ReportPanel()));

        btnLogout.addActionListener(e -> logout());

        menuPanel.add(logo);
        menuPanel.add(userInfo);
        menuPanel.add(btnSell);
        menuPanel.add(btnImport);
        menuPanel.add(btnProduct);
        menuPanel.add(btnCustomer);
        menuPanel.add(btnSupplier);
        menuPanel.add(btnEmployee);
        menuPanel.add(btnReport);
        menuPanel.add(btnLogout);

        add(menuPanel, BorderLayout.WEST);
    }

    private void initContent() {
        contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, String iconPath) {

    ImageIcon icon = new ImageIcon(getClass().getResource(iconPath));

    Image img = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);

    icon = new ImageIcon(img);

    JButton button = new JButton(text, icon);

    button.setFont(new Font("Arial", Font.BOLD, 16));
    button.setFocusPainted(false);

    button.setBackground(Color.WHITE);

    button.setForeground(new Color(30, 80, 160));

    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    button.setHorizontalAlignment(SwingConstants.LEFT);

    button.setIconTextGap(15);

    button.setMargin(new Insets(5,15,5,5));

    return button;
}

    private void applyPermission() {
        String role = Session.getCurrentRoleName();

        if (role.equals("Admin")) {
            btnSell.setVisible(true);
            btnImport.setVisible(true);
            btnProduct.setVisible(true);
            btnCustomer.setVisible(true);
            btnSupplier.setVisible(true);
            btnEmployee.setVisible(true);
            btnReport.setVisible(true);
        } else if (role.equals("NhanVienBanHang")) {
            btnSell.setVisible(true);
            btnCustomer.setVisible(true);
            btnReport.setVisible(true);

            btnImport.setVisible(false);
            btnProduct.setVisible(false);
            btnSupplier.setVisible(false);
            btnEmployee.setVisible(false);
        } else if (role.equals("NhanVienKho")) {
            btnImport.setVisible(true);
            btnProduct.setVisible(true);
            btnSupplier.setVisible(true);

            btnSell.setVisible(false);
            btnCustomer.setVisible(false);
            btnEmployee.setVisible(false);
            btnReport.setVisible(false);
        } else {
            btnSell.setVisible(false);
            btnImport.setVisible(false);
            btnProduct.setVisible(false);
            btnCustomer.setVisible(false);
            btnSupplier.setVisible(false);
            btnEmployee.setVisible(false);
            btnReport.setVisible(false);
        }
    }

    private void openDefaultPanel() {
        String role = Session.getCurrentRoleName();

        if (role.equals("Admin")) {
            showPanel(new ReportPanel());
        } else if (role.equals("NhanVienBanHang")) {
            showPanel(new SalesPanel());
        } else if (role.equals("NhanVienKho")) {
            showPanel(new ImportPanel());
        } else {
            showPanel(new PlaceholderPanel("KHÔNG CÓ QUYỀN", "Tài khoản này chưa được cấp quyền sử dụng hệ thống."));
        }
    }

    private void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn đăng xuất không?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            Session.clear();

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

            dispose();
        }
    }
}