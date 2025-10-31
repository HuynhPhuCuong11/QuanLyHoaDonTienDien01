package ElectricityBill.business.EditElectricityBill;

import java.util.Date;

import ElectricityBill.business.ElectricityBill;
import ElectricityBill.business.ElectricityBillFactory;
import ElectricityBill.business.OpenEditElectricityBill.OpenEditElectricityBillRequestDTO;
import ElectricityBill.persistence.EditElectricityBill.EditElectricityBillDAOGateway;
import ElectricityBill.persistence.ElectricityBillDTO;

/**
 * Use case for editing electricity bills
 * Handles business logic validation and orchestrates the edit bill process
 */
public class EditElectricityBillUseCase {
    private EditElectricityBillDAOGateway daoGateway;
    
    public EditElectricityBillUseCase(EditElectricityBillDAOGateway daoGateway) {
        if (daoGateway == null) {
            throw new IllegalArgumentException("DAO Gateway không được để trống");
        }
        this.daoGateway = daoGateway;
    }
    
    /**
     * Execute the edit bill use case
     * @param request The request containing updated bill information
     * @return Response containing operation result
     */
    public EditElectricityBillResponseDTO execute(OpenEditElectricityBillRequestDTO request) {
        EditElectricityBillResponseDTO response = new EditElectricityBillResponseDTO();
        
        try {
            // Validate request
            validateRequest(request);
            
            // Check if bill exists
            if (!daoGateway.checkBillExists(request.id.trim())) {
                response.success = false;
                response.message = "Hóa đơn với mã " + request.id.trim() + " không tồn tại";
                return response;
            }
            
            // Convert request DTO to persistence DTO
            ElectricityBillDTO billDTO = convertRequestToDTO(request);
            
            // Create business object to calculate total amount
            ElectricityBill bill = ElectricityBillFactory.createBill(billDTO);
            if (bill == null) {
                response.success = false;
                response.message = "Không thể tạo hóa đơn với loại khách hàng này";
                return response;
            }
            
            // Calculate and set total amount
            billDTO.totalAmount = bill.calculateTotalAmount();
            
            // Validate calculated amount
            if (billDTO.totalAmount <= 0) {
                response.success = false;
                response.message = "Tổng tiền tính toán không hợp lệ";
                return response;
            }
            
            // Update in database
            boolean updateResult = daoGateway.update(billDTO);
            
            if (updateResult) {
                response.success = true;
                response.message = "Cập nhật hóa đơn thành công";
                response.billId = request.id.trim();
                response.totalAmount = billDTO.totalAmount;
            } else {
                response.success = false;
                response.message = "Lỗi khi cập nhật hóa đơn vào cơ sở dữ liệu";
            }
            
        } catch (IllegalArgumentException e) {
            response.success = false;
            response.message = e.getMessage();
        } catch (Exception e) {
            response.success = false;
            response.message = "Lỗi hệ thống: " + e.getMessage();
            e.printStackTrace();
        }
        
        return response;
    }
    
    /**
     * Validate the request data
     * @param request The request to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateRequest(OpenEditElectricityBillRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu yêu cầu không được để trống");
        }
        
        // Basic field validation
        if (request.id == null || request.id.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã hóa đơn không được để trống");
        }
        
        if (request.customerName == null || request.customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống");
        }
        
        if (request.customerName.trim().length() > 100) {
            throw new IllegalArgumentException("Tên khách hàng không được vượt quá 100 ký tự");
        }
        
        if (request.billDate == null) {
            throw new IllegalArgumentException("Ngày hóa đơn không được để trống");
        }
        
        if (request.billDate.after(new Date())) {
            throw new IllegalArgumentException("Ngày hóa đơn không được là ngày trong tương lai");
        }
        
        if (request.quantityKW <= 0) {
            throw new IllegalArgumentException("Số lượng điện tiêu thụ phải lớn hơn 0");
        }
        
        if (request.quantityKW > 10000) {
            throw new IllegalArgumentException("Số lượng điện tiêu thụ không hợp lý (quá lớn)");
        }
        
        if (request.unitPrice <= 0) {
            throw new IllegalArgumentException("Đơn giá phải lớn hơn 0");
        }
        
        if (request.unitPrice > 100000) {
            throw new IllegalArgumentException("Đơn giá không hợp lý (quá lớn)");
        }
        
        // Validate customer type specific fields
        if (request.customerTypeId == 1) { // Vietnamese customer
            validateVietnameseCustomer(request);
        } else if (request.customerTypeId == 2) { // Foreign customer
            validateForeignCustomer(request);
        } else {
            throw new IllegalArgumentException("Loại khách hàng không hợp lệ");
        }
    }
    
    /**
     * Validate Vietnamese customer specific fields
     */
    private void validateVietnameseCustomer(OpenEditElectricityBillRequestDTO request) {
        if (request.customerCategoryId == null) {
            throw new IllegalArgumentException("Loại khách hàng Việt Nam không được để trống");
        }
        
        if (request.customerCategoryId < 1 || request.customerCategoryId > 3) {
            throw new IllegalArgumentException("Loại khách hàng Việt Nam không hợp lệ");
        }
        
        if (request.quota == null || request.quota <= 0) {
            throw new IllegalArgumentException("Định mức phải lớn hơn 0");
        }
        
        if (request.quota > 10000) {
            throw new IllegalArgumentException("Định mức không hợp lý (quá lớn)");
        }
    }
    
    /**
     * Validate Foreign customer specific fields
     */
    private void validateForeignCustomer(OpenEditElectricityBillRequestDTO request) {
        if (request.nationality == null || request.nationality.trim().isEmpty()) {
            throw new IllegalArgumentException("Quốc tịch không được để trống");
        }
        
        if (request.nationality.trim().length() > 50) {
            throw new IllegalArgumentException("Quốc tịch không được vượt quá 50 ký tự");
        }
    }
    
    /**
     * Convert request DTO to persistence DTO
     */
    private ElectricityBillDTO convertRequestToDTO(OpenEditElectricityBillRequestDTO request) {
        ElectricityBillDTO dto = new ElectricityBillDTO();
        
        dto.id = request.id.trim();
        dto.customerName = request.customerName.trim();
        dto.billDate = request.billDate;
        dto.quantityKW = request.quantityKW;
        dto.unitPrice = request.unitPrice;
        
        // Set customer type specific data
        if (request.customerTypeId == 1) {
            dto.customerType = "VIETNAMESE";
            dto.customerCategory = getCustomerCategoryName(request.customerCategoryId);
            dto.quota = request.quota;
        } else if (request.customerTypeId == 2) {
            dto.customerType = "FOREIGN";
            dto.nationality = request.nationality.trim();
        }
        
        return dto;
    }
    
    /**
     * Map customer category ID to name
     */
    private String getCustomerCategoryName(Integer categoryId) {
        switch (categoryId) {
            case 1:
                return "SINH_HOAT";
            case 2:
                return "KINH_DOANH";
            case 3:
                return "SAN_XUAT";
            default:
                throw new IllegalArgumentException("Loại khách hàng không hợp lệ: " + categoryId);
        }
    }
    
    /**
     * Close the DAO connection - ADDED: Proper resource cleanup
     */
    public void close() {
        if (daoGateway != null) {
            try {
                daoGateway.close();
            } catch (Exception e) {
                System.err.println("Error closing DAO: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}