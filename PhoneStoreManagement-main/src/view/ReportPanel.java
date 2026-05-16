package view;

import dao.ReportDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;

public class ReportPanel extends JPanel {

    private ReportDAO reportDAO;
    private DecimalFormat formatter;

    private JLabel lblRevenue;
    private JLabel lblOrders;
    private JLabel lblSoldProducts;
    private JLabel lblLowStock;

    private JTable orderTable;
    private DefaultTableModel orderModel;

    private JButton btnReload;
    private JButton btnViewDetail;

    public ReportPanel() {
        reportDAO = new ReportDAO();
        formatter = new DecimalFormat("#,###");

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));

        initTopPanel();
        initOrderTable();

        loadReportData();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 247, 250));

        JLabel title = new JLabel("THỐNG KÊ / HÓA ĐƠN BÁN HÀNG");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(30, 80, 160));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        topPanel.add(title, BorderLayout.NORTH);

        JPanel cardPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        cardPanel.setBackground(new Color(245, 247, 250));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        lblRevenue = new JLabel();
        lblOrders = new JLabel();
        lblSoldProducts = new JLabel();
        lblLowStock = new JLabel();

        cardPanel.add(createCard("Tổng doanh thu", lblRevenue, new Color(30, 80, 160)));
        cardPanel.add(createCard("Tổng hóa đơn", lblOrders, new Color(20, 120, 60)));
        cardPanel.add(createCard("Sản phẩm đã bán", lblSoldProducts, new Color(180, 100, 30)));
        cardPanel.add(createCard("Sắp hết hàng", lblLowStock, new Color(180, 40, 40)));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setBackground(new Color(245, 247, 250));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));

        btnReload = new JButton("Tải lại");
        btnViewDetail = new JButton("Xem chi tiết hóa đơn");

        btnReload.setPreferredSize(new Dimension(120, 35));
        btnViewDetail.setPreferredSize(new Dimension(180, 35));

        actionPanel.add(btnReload);
        actionPanel.add(btnViewDetail);

        JPanel centerTop = new JPanel(new BorderLayout());
        centerTop.setBackground(new Color(245, 247, 250));
        centerTop.add(cardPanel, BorderLayout.CENTER);
        centerTop.add(actionPanel, BorderLayout.SOUTH);

        topPanel.add(centerTop, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        btnReload.addActionListener(e -> loadReportData());
        btnViewDetail.addActionListener(e -> showOrderDetail());
    }

    private JPanel createCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(Color.DARK_GRAY);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        valueLabel.setForeground(color);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private void initOrderTable() {
        orderModel = new DefaultTableModel();
        orderTable = new JTable(orderModel);

        orderTable.setRowHeight(28);
        orderTable.setFont(new Font("Arial", Font.PLAIN, 14));
        orderTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn bán hàng"));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(245, 247, 250));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);
    }

    private void loadReportData() {
        double revenue = reportDAO.getTotalRevenue();
        int orders = reportDAO.getTotalOrders();
        int soldProducts = reportDAO.getTotalSoldProducts();
        int lowStock = reportDAO.getLowStockCount();

        lblRevenue.setText(formatter.format(revenue) + " VNĐ");
        lblOrders.setText(String.valueOf(orders));
        lblSoldProducts.setText(String.valueOf(soldProducts));
        lblLowStock.setText(String.valueOf(lowStock));

        orderModel = reportDAO.getOrderTableModel();

        formatMoneyColumn(orderModel, 5);
        formatMoneyColumn(orderModel, 6);
        formatMoneyColumn(orderModel, 7);

        orderTable.setModel(orderModel);

        if (orderTable.getColumnModel().getColumnCount() > 0) {
            orderTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            orderTable.getColumnModel().getColumn(1).setPreferredWidth(150);
            orderTable.getColumnModel().getColumn(2).setPreferredWidth(160);
            orderTable.getColumnModel().getColumn(3).setPreferredWidth(100);
            orderTable.getColumnModel().getColumn(4).setPreferredWidth(130);
            orderTable.getColumnModel().getColumn(8).setPreferredWidth(200);
        }
    }

    private void formatMoneyColumn(DefaultTableModel model, int columnIndex) {
        for (int i = 0; i < model.getRowCount(); i++) {
            Object value = model.getValueAt(i, columnIndex);

            try {
                double money = Double.parseDouble(value.toString());
                model.setValueAt(formatter.format(money), i, columnIndex);
            } catch (Exception e) {
                model.setValueAt("0", i, columnIndex);
            }
        }
    }

    private void showOrderDetail() {
        int row = orderTable.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xem chi tiết!");
            return;
        }

        int orderId = Integer.parseInt(orderTable.getValueAt(row, 0).toString());

        DefaultTableModel detailModel = reportDAO.getOrderDetailTableModel(orderId);

        formatMoneyColumn(detailModel, 3);
        formatMoneyColumn(detailModel, 4);

        JTable detailTable = new JTable(detailModel);
        detailTable.setRowHeight(28);
        detailTable.setFont(new Font("Arial", Font.PLAIN, 14));
        detailTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(detailTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));

        String customerName = orderTable.getValueAt(row, 2).toString();
        String phone = orderTable.getValueAt(row, 3).toString();
        String orderDate = orderTable.getValueAt(row, 1).toString();
        String finalAmount = orderTable.getValueAt(row, 7).toString();

        JPanel panel = new JPanel(new BorderLayout());

        JTextArea info = new JTextArea();
        info.setEditable(false);
        info.setFont(new Font("Arial", Font.PLAIN, 14));
        info.setText(
                "Mã hóa đơn: " + orderId + "\n"
                        + "Khách hàng: " + customerName + "\n"
                        + "Số điện thoại: " + phone + "\n"
                        + "Ngày bán: " + orderDate + "\n"
                        + "Thành tiền: " + finalAmount + " VNĐ\n"
        );

        panel.add(info, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(
                this,
                panel,
                "Chi tiết hóa đơn #" + orderId,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}