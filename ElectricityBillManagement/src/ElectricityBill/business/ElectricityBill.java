package ElectricityBill.business;

import java.util.Date;

public abstract class ElectricityBill {
	protected String id;
    protected String customerName;
    protected Date billDate;
    protected double quantityKW; // số KW tiêu thụ
    protected double unitPrice; // đơn giá

    protected ElectricityBill(String id, String customerName, Date billDate, double quantity, double unitPrice) {
        this.id = id;
        this.customerName = customerName;
        this.billDate = billDate;
        this.quantityKW = quantity;
        this.unitPrice = unitPrice;
    }

    // Phương thức trừu tượng để tính thành tiền
    public abstract double calculateTotalAmount();

    // Getter methods
    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public Date getBillDate() { return billDate; }
    public double getQuantity() { return quantityKW; }
    public double getUnitPrice() { return unitPrice; }

    // Setter methods
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setBillDate(Date billDate) { this.billDate = billDate; }
    public void setQuantity(double quantity) { this.quantityKW = quantity; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}
