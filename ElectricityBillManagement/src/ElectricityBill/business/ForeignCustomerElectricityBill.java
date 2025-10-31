package ElectricityBill.business;

import java.util.Date;

public class ForeignCustomerElectricityBill extends ElectricityBill{
	private String nationality; // quốc tịch

    public ForeignCustomerElectricityBill(String id, String customerName, Date billDate,
                      double quantityKW, double unitPrice, String nationality) {
        super(id, customerName, billDate, quantityKW, unitPrice);
        this.nationality = nationality;
    }

    @Override
    public double calculateTotalAmount() {
        return quantityKW * unitPrice;
    }

    // Getters and setters
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
}
