package ElectricityBill.persistence.AddElectricityBill;

import java.util.Date;

/**
 * Data Transfer Object for Add Electricity Bill request at persistence layer
 * Contains all necessary data for database operations
 */
public class AddElectricityBillRequestDTO {
    public String id;
    public String customerName;
    public Date billDate;
    public String customerType; // VIETNAMESE, FOREIGN
    public double quantityKW;
    public double unitPrice;
    public double totalAmount;
    
    // Vietnamese customer specific fields
    public String customerCategory; // SINH_HOAT, KINH_DOANH, SAN_XUAT
    public Double quota;
    
    // Foreign customer specific fields
    public String nationality;
    
    public AddElectricityBillRequestDTO() {
        super();
    }
    
    public AddElectricityBillRequestDTO(String id, String customerName, Date billDate, 
                                      String customerType, double quantityKW, double unitPrice, 
                                      double totalAmount, String customerCategory, Double quota, 
                                      String nationality) {
        this.id = id;
        this.customerName = customerName;
        this.billDate = billDate;
        this.customerType = customerType;
        this.quantityKW = quantityKW;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.customerCategory = customerCategory;
        this.quota = quota;
        this.nationality = nationality;
    }
    
    /**
     * Validates the DTO for basic constraints
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return id != null && !id.trim().isEmpty() &&
               customerName != null && !customerName.trim().isEmpty() &&
               billDate != null &&
               customerType != null && !customerType.trim().isEmpty() &&
               quantityKW > 0 &&
               unitPrice > 0 &&
               totalAmount > 0;
    }
    
    /**
     * Checks if this is a Vietnamese customer
     * @return true if Vietnamese customer, false otherwise
     */
    public boolean isVietnameseCustomer() {
        return "VIETNAMESE".equalsIgnoreCase(customerType);
    }
    
    /**
     * Checks if this is a Foreign customer
     * @return true if Foreign customer, false otherwise
     */
    public boolean isForeignCustomer() {
        return "FOREIGN".equalsIgnoreCase(customerType);
    }
    
    @Override
    public String toString() {
        return "AddElectricityBillRequestDTO{" +
                "id='" + id + '\'' +
                ", customerName='" + customerName + '\'' +
                ", billDate=" + billDate +
                ", customerType='" + customerType + '\'' +
                ", quantityKW=" + quantityKW +
                ", unitPrice=" + unitPrice +
                ", totalAmount=" + totalAmount +
                ", customerCategory='" + customerCategory + '\'' +
                ", quota=" + quota +
                ", nationality='" + nationality + '\'' +
                '}';
    }
}