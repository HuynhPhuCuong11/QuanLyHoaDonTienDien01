package ElectricityBill.business.AddElectricityBill;

public class AddElectricityBillResponseDTO {
    public boolean success;
    public String message;
    public String billId;
    public double totalAmount;
    
    public AddElectricityBillResponseDTO() {
        this.success = false;
        this.message = "";
        this.billId = "";
        this.totalAmount = 0.0;
    }
}