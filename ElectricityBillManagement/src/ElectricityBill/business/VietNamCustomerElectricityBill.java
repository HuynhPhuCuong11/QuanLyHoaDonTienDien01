package ElectricityBill.business;

import java.util.Date;

public class VietNamCustomerElectricityBill extends ElectricityBill {
    private String customerCategory;
    private double quota; // định mức

    public VietNamCustomerElectricityBill(String id, String customerName, Date billDate,
                         double quantityKW, double unitPrice, 
                         String customerCategory, double quota) {
        super(id, customerName, billDate, quantityKW, unitPrice);
        this.customerCategory = customerCategory;
        this.quota = quota;
    }

    @Override
    public double calculateTotalAmount() {
        if (quantityKW <= quota) {
            return quantityKW * unitPrice;
        } else {
            double baseAmount = quota * unitPrice;
            double excessAmount = (quantityKW - quota) * unitPrice * 2.5;
            return baseAmount + excessAmount;
        }
    }

    // Getters and setters
    public String getCustomerCategory() { 
        return customerCategory; 
    }
    
    public void setCustomerCategory(String customerCategory) { 
        this.customerCategory = customerCategory; 
    }
    
    public double getQuota() { 
        return quota; 
    }
    
    public void setQuota(double quota) { 
        this.quota = quota; 
    }
    
    // Helper method to get display name for customer category
    public String getCustomerCategoryDisplayName() {
        switch (customerCategory) {
            case "SINH_HOAT":
                return "Sinh hoạt";
            case "KINH_DOANH":
                return "Kinh doanh";
            case "SAN_XUAT":
                return "Sản xuất";
            default:
                return customerCategory;
        }
    }
}