package ElectricityBill.persistence.DeleteElectricityBill;

public class DeleteElectricityBillDTO {
    public String id;
    public boolean isDeleted;
    public String errorMessage;
    public String customerName;
    public String billDate;
    public String customerType;
    public String quantityKW;
    public String unitPrice;
    public String totalAmount;
    public String additionalInfo; // Stores customerCategory + quota (VN) or nationality (foreign)
}