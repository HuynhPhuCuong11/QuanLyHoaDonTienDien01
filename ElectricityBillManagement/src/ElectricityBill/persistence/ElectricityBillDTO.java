package ElectricityBill.persistence;

import java.util.Date;

public class ElectricityBillDTO {
    public String id;
    public String customerName;
    public Date billDate;
    public String customerType; // VIETNAMESE, FOREIGN
    public Double quantityKW;
    public Double unitPrice;
    public Double totalAmount;
    
    // Vietnamese customer specific fields
    public String customerCategory; // SINH_HOAT, KINH_DOANH, SAN_XUAT
    public Double quota;
    
    // Foreign customer specific fields
    public String nationality;
}
