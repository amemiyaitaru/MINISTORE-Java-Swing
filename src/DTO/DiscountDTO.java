package DTO;

import java.sql.Date;

public class DiscountDTO {
    private int discountId;
    private String code;
    private String name;
    private double percentage;
    private Date startDate;
    private Date endDate;
    private int status;

    public DiscountDTO() {}

    public DiscountDTO(int discountId, String code, String name, double percentage, Date startDate, Date endDate, int status) {
        this.discountId = discountId;
        this.code = code;
        this.name = name;
        this.percentage = percentage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public int getDiscountId() { return discountId; }
    public void setDiscountId(int discountId) { this.discountId = discountId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}