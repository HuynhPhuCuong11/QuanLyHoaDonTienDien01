package ElectricityBill.business.OpenEditElectricityBill;

import java.util.Date;

public class OpenEditElectricityBillRequestDTO {
    public String id;
    public String customerName;
    public Date billDate;
    public int customerTypeId;
    public Integer customerCategoryId; // Optional for Vietnamese customers
    public Double quota; // Optional for Vietnamese customers
    public String nationality; // Optional for Foreign customers
    public double quantityKW;
    public double unitPrice;
    
    public OpenEditElectricityBillRequestDTO() {
        super();
    }
}