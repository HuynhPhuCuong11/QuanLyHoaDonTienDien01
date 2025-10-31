package ElectricityBill.business.MonthFilter;

import java.util.List;

import ElectricityBill.business.ElectricityBillViewDTO;

public class ElectricityBillMonthFilterResult {
    public int month;
    public int year;
    public List<ElectricityBillViewDTO> billList;
    public int totalBills;
    public double totalAmount;
    public double averageAmount;
    public boolean success;
    public String message;
    
    public ElectricityBillMonthFilterResult() {
        this.success = false;
        this.message = "";
        this.totalBills = 0;
        this.totalAmount = 0.0;
        this.averageAmount = 0.0;
    }
}