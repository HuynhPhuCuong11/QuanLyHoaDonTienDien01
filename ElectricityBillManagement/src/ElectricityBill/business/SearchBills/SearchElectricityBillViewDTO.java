package ElectricityBill.business.SearchBills;

import java.util.Date;

public class SearchElectricityBillViewDTO {
    public String id;
    public String customerName;
    public Date billDate;
    public String customerType;
    public double quantityKW;
    public double unitPrice;
    public double totalAmount;
    public String customerCategory; // For Vietnamese customers
    public double quota; // For Vietnamese customers  
    public String nationality; // For Foreign customers
}