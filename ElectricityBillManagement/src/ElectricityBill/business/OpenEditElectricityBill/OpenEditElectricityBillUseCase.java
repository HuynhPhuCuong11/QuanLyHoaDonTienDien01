package ElectricityBill.business.OpenEditElectricityBill;

import ElectricityBill.persistence.OpenEditElectricityBill.OpenEditElectricityBillDAOGateway;
import ElectricityBill.persistence.ElectricityBillDTO;
import ElectricityBill.business.ElectricityBill;
import ElectricityBill.business.ElectricityBillFactory;

/**
 * Use case for opening edit electricity bill form
 * Retrieves existing bill data for editing
 */
public class OpenEditElectricityBillUseCase {
    private OpenEditElectricityBillDAOGateway daoGateway;
    
    public OpenEditElectricityBillUseCase(OpenEditElectricityBillDAOGateway daoGateway) {
        this.daoGateway = daoGateway;
    }
    
    /**
     * Execute the open edit bill use case
     * @param billId The ID of the bill to edit
     * @return Response containing bill data for editing
     */
    public OpenEditElectricityBillResponseDTO execute(String billId) {
        OpenEditElectricityBillResponseDTO response = new OpenEditElectricityBillResponseDTO();
        
        try {
            // Validate input
            if (billId == null || billId.trim().isEmpty()) {
                response.success = false;
                response.message = "Mã hóa đơn không được để trống";
                return response;
            }
            
            // Get bill data from database
            ElectricityBillDTO billDTO = daoGateway.getBillById(billId.trim());
            
            if (billDTO == null) {
                response.success = false;
                response.message = "Không tìm thấy hóa đơn với mã " + billId.trim();
                return response;
            }
            
            // Create business object to validate data
            ElectricityBill bill = ElectricityBillFactory.createBill(billDTO);
            if (bill == null) {
                response.success = false;
                response.message = "Dữ liệu hóa đơn không hợp lệ";
                return response;
            }
            
            // Convert to response DTO
            response.success = true;
            response.message = "Lấy dữ liệu hóa đơn thành công";
            response.billData = convertToRequestDTO(billDTO);
            
        } catch (Exception e) {
            response.success = false;
            response.message = "Lỗi hệ thống: " + e.getMessage();
            e.printStackTrace();
        }
        
        return response;
    }
    
    /**
     * Convert ElectricityBillDTO to OpenEditElectricityBillRequestDTO
     */
    private OpenEditElectricityBillRequestDTO convertToRequestDTO(ElectricityBillDTO dto) {
        OpenEditElectricityBillRequestDTO requestDTO = new OpenEditElectricityBillRequestDTO();
        
        requestDTO.id = dto.id;
        requestDTO.customerName = dto.customerName;
        requestDTO.billDate = dto.billDate;
        requestDTO.quantityKW = dto.quantityKW != null ? dto.quantityKW : 0;
        requestDTO.unitPrice = dto.unitPrice != null ? dto.unitPrice : 0;
        
        // Set customer type specific data
        if ("VIETNAMESE".equals(dto.customerType)) {
            requestDTO.customerTypeId = 1;
            requestDTO.customerCategoryId = getCustomerCategoryId(dto.customerCategory);
            requestDTO.quota = dto.quota;
        } else if ("FOREIGN".equals(dto.customerType)) {
            requestDTO.customerTypeId = 2;
            requestDTO.nationality = dto.nationality;
        }
        
        return requestDTO;
    }
    
    /**
     * Map customer category name to ID
     */
    private Integer getCustomerCategoryId(String categoryName) {
        if (categoryName == null) return null;
        
        switch (categoryName) {
            case "SINH_HOAT":
                return 1;
            case "KINH_DOANH":
                return 2;
            case "SAN_XUAT":
                return 3;
            default:
                return null;
        }
    }
}