package model;

public class ImportDetail {
    private int productId;
    private String productName;
    private int quantity;
    private double importPrice;
    private double total;

    public ImportDetail() {
    }

    public ImportDetail(int productId, String productName, int quantity, double importPrice, double total) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.importPrice = importPrice;
        this.total = total;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getImportPrice() {
        return importPrice;
    }

    public double getTotal() {
        return total;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setImportPrice(double importPrice) {
        this.importPrice = importPrice;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}