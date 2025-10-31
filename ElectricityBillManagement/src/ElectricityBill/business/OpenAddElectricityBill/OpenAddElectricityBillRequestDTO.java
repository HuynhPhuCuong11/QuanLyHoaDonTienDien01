package ElectricityBill.business.OpenAddElectricityBill;

import java.util.Date;

public class OpenAddElectricityBillRequestDTO {
    public String id;
    public String customerName;
    public Date billDate;
    public int customerTypeId;
    public Integer customerCategoryId; // Optional for Vietnamese customers
    public Double quota; // Optional for Vietnamese customers
    public String nationality; // Optional for Foreign customers
    public double quantityKW;
    public double unitPrice;
    
    public OpenAddElectricityBillRequestDTO() {
        super();
    }
    
    public OpenAddElectricityBillRequestDTO(String id, String customerName, Date billDate, int customerTypeId,
                           Integer customerCategoryId, Double quota, String nationality,
                           double quantityKW, double unitPrice) {
        super();
        this.id = id;
        this.customerName = customerName;
        this.billDate = billDate;
        this.customerTypeId = customerTypeId;
        this.customerCategoryId = customerCategoryId;
        this.quota = quota;
        this.nationality = nationality;
        this.quantityKW = quantityKW;
        this.unitPrice = unitPrice;
    }
}