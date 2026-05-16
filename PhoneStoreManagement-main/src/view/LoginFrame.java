package view;

import dao.UserDAO;
import model.User;
import utils.Session;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;

    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();

        setTitle("Đăng nhập hệ thống");
        setSize(430, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("PHONE STORE LOGIN", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(25, 10, 15, 10));

        mainPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        formPanel.setBackground(new Color(245, 247, 250));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 45, 10, 45));

        JLabel lblUsername = new JLabel("Username:");
        JLabel lblPassword = new JLabel("Password:");

        lblUsername.setFont(new Font("Arial", Font.BOLD, 15));
        lblPassword.setFont(new Font("Arial", Font.BOLD, 15));

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        txtUsername.setFont(new Font("Arial", Font.PLAIN, 15));
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 15));

        formPanel.add(lblUsername);
        formPanel.add(txtUsername);
        formPanel.add(lblPassword);
        formPanel.add(txtPassword);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        buttonPanel.setBackground(new Color(245, 247, 250));

        btnLogin = new JButton("Đăng nhập");
        btnExit = new JButton("Thoát");

        btnLogin.setPreferredSize(new Dimension(120, 35));
        btnExit.setPreferredSize(new Dimension(100, 35));

        btnLogin.setBackground(new Color(30, 80, 160));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);

        btnExit.setFocusPainted(false);

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnLogin.addActionListener(e -> login());
        btnExit.addActionListener(e -> System.exit(0));

        txtPassword.addActionListener(e -> login());
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập username!");
            txtUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập password!");
            txtPassword.requestFocus();
            return;
        }

        User user = userDAO.login(username, password);

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Sai tài khoản, mật khẩu hoặc tài khoản đã bị khóa!");
            return;
        }

        Session.setCurrentUser(user);

        JOptionPane.showMessageDialog(this, "Đăng nhập thành công! Xin chào " + user.getFullName());

        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);

        dispose();
    }
}