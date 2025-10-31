package ElectricityBill.business.MonthFilter;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.ElectricityBill;
import ElectricityBill.business.ElectricityBillFactory;
import ElectricityBill.business.ElectricityBillViewDTO;
import ElectricityBill.business.ForeignCustomerElectricityBill;
import ElectricityBill.business.VietNamCustomerElectricityBill;
import ElectricityBill.persistence.ElectricityBillDTO;
import ElectricityBill.persistence.MonthFilter.ElectricityBillMonthFilterDAOGateway;

public class ElectricityBillMonthFilterUseCase {
    private ElectricityBillMonthFilterDAOGateway monthFilterGateway;
    private List<ElectricityBill> filteredBills; // Mối quan hệ trực tiếp với ElectricityBill

    public ElectricityBillMonthFilterUseCase(ElectricityBillMonthFilterDAOGateway monthFilterGateway) {
        this.monthFilterGateway = monthFilterGateway;
        this.filteredBills = new ArrayList<>();
    }
    
    /**
     * Thực thi use case lọc hóa đơn theo tháng
     * @param month Tháng (1-12)
     * @param year Năm
     * @return Kết quả bao gồm danh sách hóa đơn và thống kê
     */
    public ElectricityBillMonthFilterResult execute(int month, int year) {
        // Validate input
        validateInput(month, year);
        
        // Lấy dữ liệu từ DAO
        List<ElectricityBillDTO> listDTO = monthFilterGateway.getBillsByMonth(month, year);
        int totalBills = monthFilterGateway.getTotalBillsInMonth(month, year);
        double totalAmount = monthFilterGateway.getTotalAmountInMonth(month, year);
        
        // Chuyển đổi DTO thành Business Objects và lưu trữ
        this.filteredBills = convertToBusinessObjects(listDTO);
        
        // Thực hiện business logic trên các ElectricityBill objects
        ElectricityBillMonthFilterResult result = processFilteredBills(month, year, totalBills);
        
        // Tính toán thống kê bổ sung từ business objects
        result.totalAmount = calculateTotalFromBusinessObjects();
        result.averageAmount = result.totalBills > 0 ? result.totalAmount / result.totalBills : 0.0;
        
        return result;
    }
    
    /**
     * Lấy danh sách ElectricityBill đã được lọc
     */
    public List<ElectricityBill> getFilteredBills() {
        return new ArrayList<>(filteredBills); // Return defensive copy
    }
    
    /**
     * Lấy số lượng hóa đơn Vietnamese customer
     */
    public int getVietnameseCustomerCount() {
        return (int) filteredBills.stream()
            .filter(bill -> bill instanceof VietNamCustomerElectricityBill)
            .count();
    }
    
    /**
     * Lấy số lượng hóa đơn Foreign customer
     */
    public int getForeignCustomerCount() {
        return (int) filteredBills.stream()
            .filter(bill -> bill instanceof ForeignCustomerElectricityBill)
            .count();
    }
    
    /**
     * Tính tổng tiền theo loại customer
     */
    public double getTotalAmountByCustomerType(Class<? extends ElectricityBill> customerType) {
        return filteredBills.stream()
            .filter(customerType::isInstance)
            .mapToDouble(ElectricityBill::calculateTotalAmount)
            .sum();
    }
    
    /**
     * Lấy hóa đơn có thành tiền cao nhất
     */
    public ElectricityBill getHighestAmountBill() {
        return filteredBills.stream()
            .max((b1, b2) -> Double.compare(b1.calculateTotalAmount(), b2.calculateTotalAmount()))
            .orElse(null);
    }
    
    /**
     * Lấy hóa đơn có thành tiền thấp nhất
     */
    public ElectricityBill getLowestAmountBill() {
        return filteredBills.stream()
            .min((b1, b2) -> Double.compare(b1.calculateTotalAmount(), b2.calculateTotalAmount()))
            .orElse(null);
    }
    
    private void validateInput(int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Tháng phải nằm trong khoảng từ 1 đến 12");
        }
        if (year < 1900 || year > 2100) {
            throw new IllegalArgumentException("Năm không hợp lệ");
        }
    }
    
    private List<ElectricityBill> convertToBusinessObjects(List<ElectricityBillDTO> dtos) {
        List<ElectricityBill> electricityBills = new ArrayList<>();
        for (ElectricityBillDTO dto : dtos) {
            ElectricityBill electricityBill = ElectricityBillFactory.createBill(dto);
            if (electricityBill != null) {
                electricityBills.add(electricityBill);
            }
        }
        return electricityBills;
    }
    
    private ElectricityBillMonthFilterResult processFilteredBills(int month, int year, int totalBills) {
        ElectricityBillMonthFilterResult result = new ElectricityBillMonthFilterResult();
        result.month = month;
        result.year = year;
        result.totalBills = totalBills;
        result.success = true;
        result.message = "Đã tìm thấy " + totalBills + " hóa đơn trong tháng " + month + "/" + year;
        
        // Chuyển đổi thành View DTO
        result.billList = convertToViewDTO(filteredBills);
        
        return result;
    }
    
    private double calculateTotalFromBusinessObjects() {
        return filteredBills.stream()
            .mapToDouble(ElectricityBill::calculateTotalAmount)
            .sum();
    }
    
    private List<ElectricityBillViewDTO> convertToViewDTO(List<ElectricityBill> bills) {
        List<ElectricityBillViewDTO> viewDTOs = new ArrayList<>();
        
        for (ElectricityBill bill : bills) {
            ElectricityBillViewDTO dto = new ElectricityBillViewDTO();
            dto.id = bill.getId();
            dto.customerName = bill.getCustomerName();
            dto.billDate = bill.getBillDate();
            dto.quantityKW = bill.getQuantity();
            dto.unitPrice = bill.getUnitPrice();
            dto.totalAmount = bill.calculateTotalAmount(); // Sử dụng business logic
            
            if (bill instanceof VietNamCustomerElectricityBill) {
                VietNamCustomerElectricityBill vnBill = (VietNamCustomerElectricityBill) bill;
                dto.customerType = "Việt Nam";
                dto.customerCategory = vnBill.getCustomerCategoryDisplayName();
                dto.quota = vnBill.getQuota();
            } else if (bill instanceof ForeignCustomerElectricityBill) {
                ForeignCustomerElectricityBill fgBill = (ForeignCustomerElectricityBill) bill;
                dto.customerType = "Nước ngoài";
                dto.nationality = fgBill.getNationality();
            }
            
            viewDTOs.add(dto);
        }
        
        return viewDTOs;
    }
}