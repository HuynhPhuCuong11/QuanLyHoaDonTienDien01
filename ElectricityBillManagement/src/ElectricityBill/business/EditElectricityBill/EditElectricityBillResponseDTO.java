package ElectricityBill.business.EditElectricityBill;

public class EditElectricityBillResponseDTO {
    public boolean success;
    public String message;
    public String billId;
    public double totalAmount;
    
    public EditElectricityBillResponseDTO() {
        this.success = false;
        this.message = "";
        this.billId = "";
        this.totalAmount = 0.0;
    }
}