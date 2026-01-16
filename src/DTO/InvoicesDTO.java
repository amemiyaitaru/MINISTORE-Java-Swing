package DTO;

import java.sql.Timestamp;

public class InvoicesDTO {
    // ------Attributes------
    private int id;
    private int accountId;
    private double totalAmount;
    private Timestamp createdAt;
    private int status;

    // ------Constructors------
    // Empty
    public InvoicesDTO() {}

    // Full
    public InvoicesDTO(int id, int accountId, double totalAmount, Timestamp createdAt, int status) {
        this.id = id;
        this.accountId = accountId;
        this.totalAmount = totalAmount;
        this.createdAt = createdAt;
        this.status = status;
    }

    //  Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}