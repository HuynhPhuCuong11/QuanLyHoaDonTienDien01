package ElectricityBill.business.MonthFilter;

import java.util.Date;

import ElectricityBill.business.ElectricityBill;
import ElectricityBill.business.ElectricityBillFactory;
import ElectricityBill.business.ForeignCustomerElectricityBill;
import ElectricityBill.business.VietNamCustomerElectricityBill;
import ElectricityBill.persistence.ElectricityBillDTO;
import ElectricityBill.persistence.MonthFilter.ElectricityBillMonthFilterDTO;

public class ElectricityBillMonthFilterFactory {
    
    /**
     * Tạo ElectricityBill từ ElectricityBillMonthFilterDTO
     */
    public static ElectricityBill createBillFromMonthFilterDTO(ElectricityBillMonthFilterDTO dto) {
        if (dto == null) {
            return null;
        }
        
        // Chuyển đổi sang ElectricityBillDTO để sử dụng factory có sẵn
        ElectricityBillDTO standardDTO = convertToStandardDTO(dto);
        
        // Sử dụng factory có sẵn
        return ElectricityBillFactory.createBill(standardDTO);
    }
    
    /**
     * Tạo VietNamCustomerElectricityBill từ month filter DTO
     */
    public static VietNamCustomerElectricityBill createVietNamBillFromMonthFilterDTO(
            ElectricityBillMonthFilterDTO dto) {
        if (dto == null || !"VIETNAMESE".equalsIgnoreCase(dto.customerType)) {
            return null;
        }
        
        return new VietNamCustomerElectricityBill(
            dto.id,
            dto.customerName,
            dto.billDate,
            dto.quantityKW != null ? dto.quantityKW : 0,
            dto.unitPrice != null ? dto.unitPrice : 0,
            dto.customerCategory != null ? dto.customerCategory : "",
            dto.quota != null ? dto.quota : 0
        );
    }
    
    /**
     * Tạo ForeignCustomerElectricityBill từ month filter DTO
     */
    public static ForeignCustomerElectricityBill createForeignBillFromMonthFilterDTO(
            ElectricityBillMonthFilterDTO dto) {
        if (dto == null || !"FOREIGN".equalsIgnoreCase(dto.customerType)) {
            return null;
        }
        
        return new ForeignCustomerElectricityBill(
            dto.id,
            dto.customerName,
            dto.billDate,
            dto.quantityKW != null ? dto.quantityKW : 0,
            dto.unitPrice != null ? dto.unitPrice : 0,
            dto.nationality != null ? dto.nationality : ""
        );
    }
    
    /**
     * Chuyển đổi ElectricityBillMonthFilterDTO sang ElectricityBillDTO
     */
    private static ElectricityBillDTO convertToStandardDTO(ElectricityBillMonthFilterDTO monthFilterDTO) {
        ElectricityBillDTO dto = new ElectricityBillDTO();
        dto.id = monthFilterDTO.id;
        dto.customerName = monthFilterDTO.customerName;
        dto.billDate = monthFilterDTO.billDate;
        dto.customerType = monthFilterDTO.customerType;
        dto.quantityKW = monthFilterDTO.quantityKW;
        dto.unitPrice = monthFilterDTO.unitPrice;
        dto.totalAmount = monthFilterDTO.totalAmount;
        dto.customerCategory = monthFilterDTO.customerCategory;
        dto.quota = monthFilterDTO.quota;
        dto.nationality = monthFilterDTO.nationality;
        return dto;
    }
    
    /**
     * Tạo ElectricityBillMonthFilterDTO từ ElectricityBillDTO với thông tin tháng/năm
     */
    public static ElectricityBillMonthFilterDTO createMonthFilterDTO(
            ElectricityBillDTO standardDTO, int month, int year) {
        if (standardDTO == null) {
            return null;
        }
        
        ElectricityBillMonthFilterDTO monthFilterDTO = new ElectricityBillMonthFilterDTO();
        monthFilterDTO.id = standardDTO.id;
        monthFilterDTO.customerName = standardDTO.customerName;
        monthFilterDTO.billDate = standardDTO.billDate;
        monthFilterDTO.customerType = standardDTO.customerType;
        monthFilterDTO.quantityKW = standardDTO.quantityKW;
        monthFilterDTO.unitPrice = standardDTO.unitPrice;
        monthFilterDTO.totalAmount = standardDTO.totalAmount;
        monthFilterDTO.customerCategory = standardDTO.customerCategory;
        monthFilterDTO.quota = standardDTO.quota;
        monthFilterDTO.nationality = standardDTO.nationality;
        monthFilterDTO.month = month;
        monthFilterDTO.year = year;
        
        return monthFilterDTO;
    }
    
    /**
     * Validate month filter data
     */
    public static boolean isValidMonthFilterData(int month, int year) {
        return month >= 1 && month <= 12 && year >= 1900 && year <= 2100;
    }
    
    /**
     * Tạo empty month filter DTO với thông tin tháng/năm
     */
    public static ElectricityBillMonthFilterDTO createEmptyMonthFilterDTO(int month, int year) {
        ElectricityBillMonthFilterDTO dto = new ElectricityBillMonthFilterDTO();
        dto.month = month;
        dto.year = year;
        dto.quantityKW = 0.0;
        dto.unitPrice = 0.0;
        dto.totalAmount = 0.0;
        dto.billDate = new Date();
        return dto;
    }
}