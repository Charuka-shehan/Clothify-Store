package model;

public class OrderItem {

    private String productId;
    private String productName;
    private int availableQty;
    private int quantity;
    private double unitPrice;
    private double unitTotalPrice;

    public OrderItem(String productId, String productName, int availableQty ,int quantity, double unitPrice) {

        this.productId = productId;
        this.productName = productName;
        this.availableQty = availableQty;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.unitTotalPrice = quantity * unitPrice;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.unitTotalPrice = this.unitPrice * quantity;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public int getAvailableQty(){ return availableQty; }
    public double getUnitPrice() { return unitPrice; }
    public double getUnitTotalPrice() { return unitTotalPrice; }

}
