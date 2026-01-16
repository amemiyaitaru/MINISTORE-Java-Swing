package DTO;

public class InvoiceDetailsDTO {
    // ------Attributes------
    private int id;
    private int invoiceId;
    private int productId;
    private int quantity;
    private double unitPrice; // Snapshot of price

    private String productName;

    // ------Constructors------
    // Empty
    public InvoiceDetailsDTO() {}

    // Full
    public InvoiceDetailsDTO(int id, int invoiceId, int productId, int quantity, double unitPrice) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    //  Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getSubtotal() { return quantity * unitPrice; }
}