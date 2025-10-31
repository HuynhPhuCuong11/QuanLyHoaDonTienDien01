package ElectricityBill.business.AddElectricityBill;

import java.util.Date;
import java.util.Calendar;

import ElectricityBill.business.ElectricityBill;
import ElectricityBill.business.ElectricityBillFactory;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillRequestDTO;
import ElectricityBill.persistence.AddElectricityBill.AddElectricityBillDAOGateway;
import ElectricityBill.persistence.ElectricityBillDTO;

/**
 * Use case for adding electricity bills
 * Handles comprehensive business logic validation and orchestrates the add bill process
 * Follows Clean Architecture principles with proper error handling and validation
 */
public class AddElectricityBillUseCase {
    private AddElectricityBillDAOGateway daoGateway;
    
    // Business constants
    private static final int MAX_BILL_ID_LENGTH = 20;
    private static final int MAX_CUSTOMER_NAME_LENGTH = 100;
    private static final int MAX_NATIONALITY_LENGTH = 50;
    private static final double MAX_QUANTITY_KW = 10000.0;
    private static final double MAX_UNIT_PRICE = 100000.0;
    private static final double MAX_QUOTA = 10000.0;
    private static final int MIN_YEAR = 1970;
    
    // Customer type constants
    private static final int VIETNAMESE_CUSTOMER_TYPE_ID = 1;
    private static final int FOREIGN_CUSTOMER_TYPE_ID = 2;
    
    // Customer category constants
    private static final int SINH_HOAT_CATEGORY_ID = 1;
    private static final int KINH_DOANH_CATEGORY_ID = 2;
    private static final int SAN_XUAT_CATEGORY_ID = 3;
    
    public AddElectricityBillUseCase(AddElectricityBillDAOGateway daoGateway) {
        if (daoGateway == null) {
            throw new IllegalArgumentException("DAO Gateway không được để trống");
        }
        this.daoGateway = daoGateway;
    }
    
    /**
     * Execute the add bill use case with comprehensive validation and error handling
     * @param request The request containing bill information
     * @return Response containing operation result
     */
    public AddElectricityBillResponseDTO execute(OpenAddElectricityBillRequestDTO request) {
        AddElectricityBillResponseDTO response = new AddElectricityBillResponseDTO();
        
        try {
            // Step 1: Validate request data
            validateRequest(request);
            
            // Step 2: Normalize and clean data
            normalizeRequestData(request);
            
            // Step 3: Check business rules
            validateBusinessRules(request);
            
            // Step 4: Check if bill already exists
            if (daoGateway.checkBillExists(request.id)) {
                response.success = false;
                response.message = "Hóa đơn với mã '" + request.id + "' đã tồn tại trong hệ thống";
                return response;
            }
            
            // Step 5: Convert request DTO to persistence DTO
            ElectricityBillDTO billDTO = convertRequestToDTO(request);
            
            // Step 6: Create business object and calculate total amount
            ElectricityBill bill = ElectricityBillFactory.createBill(billDTO);
            if (bill == null) {
                response.success = false;
                response.message = "Không thể tạo hóa đơn với loại khách hàng này. Vui lòng kiểm tra lại thông tin";
                return response;
            }
            
            // Step 7: Calculate and validate total amount
            double calculatedAmount = bill.calculateTotalAmount();
            if (calculatedAmount <= 0) {
                response.success = false;
                response.message = "Tổng tiền tính toán không hợp lệ. Vui lòng kiểm tra lại số lượng và đơn giá";
                return response;
            }
            
            billDTO.totalAmount = calculatedAmount;
            
            // Step 8: Validate final calculated amount
            if (!isValidAmount(calculatedAmount)) {
                response.success = false;
                response.message = "Tổng tiền tính toán vượt quá giới hạn cho phép";
                return response;
            }
            
            // Step 9: Save to database with transaction handling
            boolean saveResult = daoGateway.save(billDTO);
            
            if (saveResult) {
                // Success case
                response.success = true;
                response.message = "Thêm hóa đơn thành công";
                response.billId = request.id;
                response.totalAmount = calculatedAmount;
                
                // Log success
                logSuccessfulAdd(request, calculatedAmount);
            } else {
                // Database save failed
                response.success = false;
                response.message = "Lỗi khi lưu hóa đơn vào cơ sở dữ liệu. Vui lòng thử lại";
            }
            
        } catch (IllegalArgumentException e) {
            // Validation errors
            response.success = false;
            response.message = e.getMessage();
            logValidationError(request, e);
            
        } catch (RuntimeException e) {
            // Business logic or database errors
            response.success = false;
            response.message = "Lỗi nghiệp vụ: " + e.getMessage();
            logRuntimeError(request, e);
            
        } catch (Exception e) {
            // Unexpected system errors
            response.success = false;
            response.message = "Lỗi hệ thống không mong muốn. Vui lòng liên hệ quản trị viên";
            logSystemError(request, e);
        }
        
        return response;
    }
    
    /**
     * Comprehensive request validation with detailed error messages
     */
    private void validateRequest(OpenAddElectricityBillRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Dữ liệu yêu cầu không được để trống");
        }
        
        // Validate Bill ID
        validateBillId(request.id);
        
        // Validate Customer Name
        validateCustomerName(request.customerName);
        
        // Validate Bill Date
        validateBillDate(request.billDate);
        
        // Validate Quantity
        validateQuantity(request.quantityKW);
        
        // Validate Unit Price
        validateUnitPrice(request.unitPrice);
        
        // Validate Customer Type
        validateCustomerType(request.customerTypeId);
        
        // Validate customer type specific fields
        if (request.customerTypeId == VIETNAMESE_CUSTOMER_TYPE_ID) {
            validateVietnameseCustomerFields(request);
        } else if (request.customerTypeId == FOREIGN_CUSTOMER_TYPE_ID) {
            validateForeignCustomerFields(request);
        }
    }
    
    /**
     * Validate Bill ID with comprehensive checks
     */
    private void validateBillId(String billId) {
        if (billId == null || billId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã hóa đơn không được để trống");
        }
        
        String trimmedId = billId.trim();
        
        if (trimmedId.length() > MAX_BILL_ID_LENGTH) {
            throw new IllegalArgumentException("Mã hóa đơn không được vượt quá " + MAX_BILL_ID_LENGTH + " ký tự");
        }
        
        // Check for invalid characters (optional - adjust based on business rules)
        if (!trimmedId.matches("^[a-zA-Z0-9_-]+$")) {
            throw new IllegalArgumentException("Mã hóa đơn chỉ được chứa chữ cái, số, gạch dưới và gạch ngang");
        }
    }
    
    /**
     * Validate Customer Name
     */
    private void validateCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống");
        }
        
        if (customerName.trim().length() > MAX_CUSTOMER_NAME_LENGTH) {
            throw new IllegalArgumentException("Tên khách hàng không được vượt quá " + MAX_CUSTOMER_NAME_LENGTH + " ký tự");
        }
        
        // Additional validation for name format
        String trimmedName = customerName.trim();
        if (trimmedName.length() < 2) {
            throw new IllegalArgumentException("Tên khách hàng phải có ít nhất 2 ký tự");
        }
    }
    
    /**
     * Validate Bill Date with business rules
     */
    private void validateBillDate(Date billDate) {
        if (billDate == null) {
            throw new IllegalArgumentException("Ngày hóa đơn không được để trống");
        }
        
        Date now = new Date();
        if (billDate.after(now)) {
            throw new IllegalArgumentException("Ngày hóa đơn không được là ngày trong tương lai");
        }
        
        // Check minimum date (adjust based on business rules)
        Calendar minDateCal = Calendar.getInstance();
        minDateCal.set(MIN_YEAR, 0, 1);
        if (billDate.before(minDateCal.getTime())) {
            throw new IllegalArgumentException("Ngày hóa đơn không hợp lệ (quá cũ)");
        }
        
        // Check if date is too old (e.g., more than 5 years ago)
        Calendar fiveYearsAgo = Calendar.getInstance();
        fiveYearsAgo.add(Calendar.YEAR, -5);
        if (billDate.before(fiveYearsAgo.getTime())) {
            throw new IllegalArgumentException("Ngày hóa đơn không được quá 5 năm trước đây");
        }
    }
    
    /**
     * Validate Quantity with business constraints
     */
    private void validateQuantity(double quantityKW) {
        if (quantityKW <= 0) {
            throw new IllegalArgumentException("Số lượng điện tiêu thụ phải lớn hơn 0");
        }
        
        if (quantityKW > MAX_QUANTITY_KW) {
            throw new IllegalArgumentException("Số lượng điện tiêu thụ không hợp lý (vượt quá " + MAX_QUANTITY_KW + " kW)");
        }
        
        // Check for reasonable precision (max 2 decimal places)
        if (!isValidPrecision(quantityKW, 2)) {
            throw new IllegalArgumentException("Số lượng điện tiêu thụ chỉ được có tối đa 2 chữ số thập phân");
        }
    }
    
    /**
     * Validate Unit Price
     */
    private void validateUnitPrice(double unitPrice) {
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Đơn giá phải lớn hơn 0");
        }
        
        if (unitPrice > MAX_UNIT_PRICE) {
            throw new IllegalArgumentException("Đơn giá không hợp lý (vượt quá " + MAX_UNIT_PRICE + ")");
        }
        
        // Check for reasonable precision
        if (!isValidPrecision(unitPrice, 2)) {
            throw new IllegalArgumentException("Đơn giá chỉ được có tối đa 2 chữ số thập phân");
        }
    }
    
    /**
     * Validate Customer Type
     */
    private void validateCustomerType(int customerTypeId) {
        if (customerTypeId != VIETNAMESE_CUSTOMER_TYPE_ID && customerTypeId != FOREIGN_CUSTOMER_TYPE_ID) {
            throw new IllegalArgumentException("Loại khách hàng không hợp lệ");
        }
    }
    
    /**
     * Validate Vietnamese customer specific fields
     */
    private void validateVietnameseCustomerFields(OpenAddElectricityBillRequestDTO request) {
        // Validate customer category
        if (request.customerCategoryId == null) {
            throw new IllegalArgumentException("Loại khách hàng Việt Nam không được để trống");
        }
        
        if (request.customerCategoryId < SINH_HOAT_CATEGORY_ID || 
            request.customerCategoryId > SAN_XUAT_CATEGORY_ID) {
            throw new IllegalArgumentException("Loại khách hàng Việt Nam không hợp lệ");
        }
        
        // Validate quota
        if (request.quota == null || request.quota <= 0) {
            throw new IllegalArgumentException("Định mức phải lớn hơn 0");
        }
        
        if (request.quota > MAX_QUOTA) {
            throw new IllegalArgumentException("Định mức không hợp lý (vượt quá " + MAX_QUOTA + ")");
        }
        
        // Business rule: Quota should be reasonable compared to quantity
        if (request.quota > request.quantityKW * 10) {
            throw new IllegalArgumentException("Định mức không hợp lý so với lượng điện tiêu thụ");
        }
        
        // Check precision
        if (!isValidPrecision(request.quota, 0)) {
            throw new IllegalArgumentException("Định mức phải là số nguyên");
        }
    }
    
    /**
     * Validate Foreign customer specific fields
     */
    private void validateForeignCustomerFields(OpenAddElectricityBillRequestDTO request) {
        if (request.nationality == null || request.nationality.trim().isEmpty()) {
            throw new IllegalArgumentException("Quốc tịch không được để trống");
        }
        
        String trimmedNationality = request.nationality.trim();
        
        if (trimmedNationality.length() > MAX_NATIONALITY_LENGTH) {
            throw new IllegalArgumentException("Quốc tịch không được vượt quá " + MAX_NATIONALITY_LENGTH + " ký tự");
        }
        
        if (trimmedNationality.length() < 2) {
            throw new IllegalArgumentException("Quốc tịch phải có ít nhất 2 ký tự");
        }
        
        // Validate nationality format (only letters and spaces)
        if (!trimmedNationality.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            throw new IllegalArgumentException("Quốc tịch chỉ được chứa chữ cái và khoảng trắng");
        }
    }
    
    /**
     * Normalize and clean request data
     */
    private void normalizeRequestData(OpenAddElectricityBillRequestDTO request) {
        // Trim and normalize strings
        request.id = request.id.trim().toUpperCase();
        request.customerName = normalizeCustomerName(request.customerName);
        
        if (request.nationality != null) {
            request.nationality = normalizeNationality(request.nationality);
        }
        
        // Round numeric values to appropriate precision
        request.quantityKW = Math.round(request.quantityKW * 100.0) / 100.0;
        request.unitPrice = Math.round(request.unitPrice * 100.0) / 100.0;
        
        if (request.quota != null) {
            request.quota = (double) Math.round(request.quota);
        }
    }
    
    /**
     * Normalize customer name
     */
    private String normalizeCustomerName(String name) {
        if (name == null) return "";
        
        // Trim and convert to proper case
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return trimmed;
        
        // Remove extra spaces
        trimmed = trimmed.replaceAll("\\s+", " ");
        
        // Convert to title case (first letter of each word capitalized)
        String[] words = trimmed.split(" ");
        StringBuilder normalized = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                if (normalized.length() > 0) {
                    normalized.append(" ");
                }
                normalized.append(word.substring(0, 1).toUpperCase())
                         .append(word.substring(1).toLowerCase());
            }
        }
        
        return normalized.toString();
    }
    
    /**
     * Normalize nationality
     */
    private String normalizeNationality(String nationality) {
        if (nationality == null) return "";
        
        String trimmed = nationality.trim();
        if (trimmed.isEmpty()) return trimmed;
        
        // Remove extra spaces and convert to title case
        trimmed = trimmed.replaceAll("\\s+", " ");
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1).toLowerCase();
    }
    
    /**
     * Validate additional business rules
     */
    private void validateBusinessRules(OpenAddElectricityBillRequestDTO request) {
        // Business rule: Total amount should not exceed a reasonable limit
        double estimatedTotal = request.quantityKW * request.unitPrice;
        if (estimatedTotal > 1000000000) { // 1 billion
            throw new IllegalArgumentException("Tổng tiền ước tính vượt quá giới hạn cho phép");
        }
        
        // Business rule: For Vietnamese customers, validate quota vs quantity relationship
        if (request.customerTypeId == VIETNAMESE_CUSTOMER_TYPE_ID && request.quota != null) {
            // If quantity is much less than quota, it might be suspicious
            if (request.quantityKW < request.quota * 0.1) {
                // This is a warning, not an error - could be logged
                logBusinessWarning("Lượng điện tiêu thụ thấp so với định mức cho hóa đơn: " + request.id);
            }
        }
    }
    
    /**
     * Convert request DTO to persistence DTO with proper mapping
     */
    private ElectricityBillDTO convertRequestToDTO(OpenAddElectricityBillRequestDTO request) {
        ElectricityBillDTO dto = new ElectricityBillDTO();
        
        // Basic information
        dto.id = request.id;
        dto.customerName = request.customerName;
        dto.billDate = request.billDate;
        dto.quantityKW = request.quantityKW;
        dto.unitPrice = request.unitPrice;
        
        // Customer type specific mapping
        if (request.customerTypeId == VIETNAMESE_CUSTOMER_TYPE_ID) {
            dto.customerType = "VIETNAMESE";
            dto.customerCategory = mapCustomerCategoryIdToName(request.customerCategoryId);
            dto.quota = request.quota;
            dto.nationality = null; // Ensure foreign fields are null
        } else if (request.customerTypeId == FOREIGN_CUSTOMER_TYPE_ID) {
            dto.customerType = "FOREIGN";
            dto.nationality = request.nationality;
            dto.customerCategory = null; // Ensure Vietnamese fields are null
            dto.quota = null;
        }
        
        return dto;
    }
    
    /**
     * Map customer category ID to name with validation
     */
    private String mapCustomerCategoryIdToName(Integer categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID không được null cho khách hàng Việt Nam");
        }
        
        switch (categoryId) {
            case SINH_HOAT_CATEGORY_ID:
                return "SINH_HOAT";
            case KINH_DOANH_CATEGORY_ID:
                return "KINH_DOANH";
            case SAN_XUAT_CATEGORY_ID:
                return "SAN_XUAT";
            default:
                throw new IllegalArgumentException("Loại khách hàng không hợp lệ: " + categoryId);
        }
    }
    
    /**
     * Check if a number has valid precision (max decimal places)
     */
    private boolean isValidPrecision(double value, int maxDecimalPlaces) {
        double multiplier = Math.pow(10, maxDecimalPlaces);
        return Math.abs(value * multiplier - Math.round(value * multiplier)) < 1e-9;
    }
    
    /**
     * Validate calculated amount is reasonable
     */
    private boolean isValidAmount(double amount) {
        return amount > 0 && amount <= 1000000000; // Max 1 billion
    }
    
    /**
     * Logging methods for different types of events
     */
    private void logSuccessfulAdd(OpenAddElectricityBillRequestDTO request, double calculatedAmount) {
        System.out.println("Successfully added bill: " + request.id + 
                         " for customer: " + request.customerName + 
                         " with total amount: " + calculatedAmount);
    }
    
    private void logValidationError(OpenAddElectricityBillRequestDTO request, IllegalArgumentException e) {
        System.err.println("Validation error for bill " + 
                         (request != null ? request.id : "unknown") + ": " + e.getMessage());
    }
    
    private void logRuntimeError(OpenAddElectricityBillRequestDTO request, RuntimeException e) {
        System.err.println("Runtime error for bill " + 
                         (request != null ? request.id : "unknown") + ": " + e.getMessage());
        e.printStackTrace();
    }
    
    private void logSystemError(OpenAddElectricityBillRequestDTO request, Exception e) {
        System.err.println("System error for bill " + 
                         (request != null ? request.id : "unknown") + ": " + e.getMessage());
        e.printStackTrace();
    }
    
    private void logBusinessWarning(String message) {
        System.out.println("Business Warning: " + message);
    }
}