package ElectricityBill.presenstation.MonthFilter;

import java.util.List;

import ElectricityBill.presenstation.MonthFilter.ElectricityBillMonthFilterViewItem;
import ElectricityBill.presenstation.Publisher;

public class ElectricityBillMonthFilterViewModel extends Publisher {
    public int month;
    public int year;
    public List<ElectricityBillMonthFilterViewItem> listItem;
    public int totalBills;
    public double totalAmount;
    public double averageAmount;
    public boolean success;
    public String message;
    
    public ElectricityBillMonthFilterViewModel() {
        this.success = false;
        this.message = "";
        this.totalBills = 0;
        this.totalAmount = 0.0;
        this.averageAmount = 0.0;
    }
    
    /**
     * Kiểm tra có dữ liệu không
     * @return true nếu có dữ liệu
     */
    public boolean hasData() {
        return listItem != null && !listItem.isEmpty();
    }
    
    /**
     * Lấy thông tin tóm tắt
     * @return Chuỗi thông tin tóm tắt
     */
    public String getSummaryInfo() {
        if (success && hasData()) {
            return String.format("Tháng %d/%d: %d hóa đơn, Tổng: %.2f VND, TB: %.2f VND", 
                                month, year, totalBills, totalAmount, averageAmount);
        } else if (success && !hasData()) {
            return String.format("Tháng %d/%d: Không có hóa đơn nào", month, year);
        } else {
            return "Lỗi: " + message;
        }
    }
}