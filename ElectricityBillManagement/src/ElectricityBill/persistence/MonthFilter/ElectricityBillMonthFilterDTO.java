package ElectricityBill.persistence.MonthFilter;

import java.util.Date;

public class ElectricityBillMonthFilterDTO {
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
    
    // Month filter specific fields
    public Integer month;
    public Integer year;
    
    public ElectricityBillMonthFilterDTO() {
        // Default constructor
    }
    
    public ElectricityBillMonthFilterDTO(String id, String customerName, Date billDate, 
                                       String customerType, Double quantityKW, Double unitPrice, 
                                       Double totalAmount) {
        this.id = id;
        this.customerName = customerName;
        this.billDate = billDate;
        this.customerType = customerType;
        this.quantityKW = quantityKW;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
    }
    
    /**
     * Copy constructor từ ElectricityBillDTO
     */
    public static ElectricityBillMonthFilterDTO fromElectricityBillDTO(
            ElectricityBill.persistence.ElectricityBillDTO dto, int month, int year) {
        ElectricityBillMonthFilterDTO monthFilterDTO = new ElectricityBillMonthFilterDTO();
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
        return monthFilterDTO;
    }
    
    @Override
    public String toString() {
        return "ElectricityBillMonthFilterDTO{" +
                "id='" + id + '\'' +
                ", customerName='" + customerName + '\'' +
                ", billDate=" + billDate +
                ", customerType='" + customerType + '\'' +
                ", quantityKW=" + quantityKW +
                ", unitPrice=" + unitPrice +
                ", totalAmount=" + totalAmount +
                ", month=" + month +
                ", year=" + year +
                '}';
    }
}