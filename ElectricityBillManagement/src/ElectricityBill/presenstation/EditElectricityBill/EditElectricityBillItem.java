package ElectricityBill.presenstation.EditElectricityBill;

public class EditElectricityBillItem {
    public String billId;
    public String customerName;
    public String billDate;
    public String customerType;
    public String customerCategory; // For Vietnamese customers
    public String quota; // For Vietnamese customers
    public String nationality; // For Foreign customers
    public String quantityKW;
    public String unitPrice;
    public String totalAmount;
    public String statusMessage;
    
    public EditElectricityBillItem() {
        this.billId = "";
        this.customerName = "";
        this.billDate = "";
        this.customerType = "";
        this.customerCategory = "";
        this.quota = "";
        this.nationality = "";
        this.quantityKW = "";
        this.unitPrice = "";
        this.totalAmount = "";
        this.statusMessage = "";
    }
}
