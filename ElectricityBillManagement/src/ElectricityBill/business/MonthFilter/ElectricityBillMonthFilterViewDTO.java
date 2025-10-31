package ElectricityBill.business.MonthFilter;

import java.util.Date;

public class ElectricityBillMonthFilterViewDTO {
    public String id;
    public String customerName;
    public Date billDate;
    public String customerType;
    public double quantityKW;
    public double unitPrice;
    public double totalAmount;
    public String customerCategory; // For Vietnamese customers
    public double quota; // For Vietnamese customers  
    public String nationality; // For Foreign customers
    
    // Month filter specific fields
    public int month;
    public int year;
    public String monthYearDisplay;
    
    public ElectricityBillMonthFilterViewDTO() {
        // Default constructor
    }
    
    public ElectricityBillMonthFilterViewDTO(String id, String customerName, Date billDate,
                                           String customerType, double quantityKW, double unitPrice,
                                           double totalAmount, int month, int year) {
        this.id = id;
        this.customerName = customerName;
        this.billDate = billDate;
        this.customerType = customerType;
        this.quantityKW = quantityKW;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.month = month;
        this.year = year;
        this.monthYearDisplay = month + "/" + year;
    }
    
    /**
     * Copy từ ElectricityBillViewDTO với thông tin tháng/năm
     */
    public static ElectricityBillMonthFilterViewDTO fromElectricityBillViewDTO(
            ElectricityBill.business.ElectricityBillViewDTO dto, int month, int year) {
        ElectricityBillMonthFilterViewDTO monthFilterDTO = new ElectricityBillMonthFilterViewDTO();
        monthFilterDTO.id = dto.id;
        monthFilterDTO.customerName = dto.customerName;
        monthFilterDTO.billDate = dto.billDate;
        monthFilterDTO.customerType = dto.customerType;
        monthFilterDTO.quantityKW = dto.quantityKW;
        monthFilterDTO.unitPrice = dto.unitPrice;
        monthFilterDTO.totalAmount = dto.totalAmount;
        monthFilterDTO.customerCategory = dto.customerCategory;
        monthFilterDTO.quota = dto.quota;
        monthFilterDTO.nationality = dto.nationality;
        monthFilterDTO.month = month;
        monthFilterDTO.year = year;
        monthFilterDTO.monthYearDisplay = month + "/" + year;
        return monthFilterDTO;
    }
    
    /**
     * Chuyển đổi về ElectricityBillViewDTO
     */
    public ElectricityBill.business.ElectricityBillViewDTO toElectricityBillViewDTO() {
        ElectricityBill.business.ElectricityBillViewDTO dto = 
            new ElectricityBill.business.ElectricityBillViewDTO();
        dto.id = this.id;
        dto.customerName = this.customerName;
        dto.billDate = this.billDate;
        dto.customerType = this.customerType;
        dto.quantityKW = this.quantityKW;
        dto.unitPrice = this.unitPrice;
        dto.totalAmount = this.totalAmount;
        dto.customerCategory = this.customerCategory;
        dto.quota = this.quota;
        dto.nationality = this.nationality;
        return dto;
    }
    
    /**
     * Lấy thông tin bổ sung cho hiển thị
     */
    public String getAdditionalInfo() {
        if ("Việt Nam".equals(customerType)) {
            return customerCategory + " (ĐM: " + String.format("%.0f", quota) + ")";
        } else {
            return nationality;
        }
    }
    
    /**
     * Định dạng số lượng KW
     */
    public String getFormattedQuantityKW() {
        return String.format("%.2f", quantityKW);
    }
    
    /**
     * Định dạng đơn giá
     */
    public String getFormattedUnitPrice() {
        return String.format("%.2f", unitPrice);
    }
    
    /**
     * Định dạng thành tiền
     */
    public String getFormattedTotalAmount() {
        return String.format("%.2f", totalAmount);
    }
    
    @Override
    public String toString() {
        return "ElectricityBillMonthFilterViewDTO{" +
                "id='" + id + '\'' +
                ", customerName='" + customerName + '\'' +
                ", billDate=" + billDate +
                ", customerType='" + customerType + '\'' +
                ", quantityKW=" + quantityKW +
                ", totalAmount=" + totalAmount +
                ", monthYearDisplay='" + monthYearDisplay + '\'' +
                '}';
    }
}