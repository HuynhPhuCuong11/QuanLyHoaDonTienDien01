package ElectricityBill.business.OpenEditElectricityBill;

public class OpenEditElectricityBillResponseDTO {
    public boolean success;
    public String message;
    public OpenEditElectricityBillRequestDTO billData;
    
    public OpenEditElectricityBillResponseDTO() {
        this.success = false;
        this.message = "";
        this.billData = null;
    }
}