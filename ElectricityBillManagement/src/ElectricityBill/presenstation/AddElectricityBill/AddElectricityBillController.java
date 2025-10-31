package ElectricityBill.presenstation.AddElectricityBill;

import java.text.SimpleDateFormat;
import ElectricityBill.business.AddElectricityBill.AddElectricityBillResponseDTO;
import ElectricityBill.business.AddElectricityBill.AddElectricityBillUseCase;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillRequestDTO;

/**
 * Controller for Add Electricity Bill feature
 * Handles the presentation layer logic and coordinates between view and business layer
 */
public class AddElectricityBillController {
    private AddElectricityBillUseCase addBillUseCase;
    private AddElectricityBillViewModel model;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    public AddElectricityBillController(AddElectricityBillUseCase addBillUseCase, 
                                      AddElectricityBillViewModel model) {
        this.addBillUseCase = addBillUseCase;
        this.model = model;
    }
    
    /**
     * Executes the add electricity bill operation
     * @param request The request containing bill information
     */
    public void execute(OpenAddElectricityBillRequestDTO request) {
        // Set loading state
        model.setLoading(true);
        
        try {
            // Execute use case
            AddElectricityBillResponseDTO response = addBillUseCase.execute(request);
            
            // Update model with response
            model.billId = response.billId;
            model.totalAmount = response.totalAmount;
            
            // Convert response to presentation item and set result
            if (response.success) {
                AddElectricityBillItem resultItem = convertToItem(request, response);
                model.setResultItem(resultItem);
                model.setSuccess(true, response.message);
            } else {
                model.setError(response.message);
            }
            
        } catch (Exception e) {
            String errorMessage = "Lỗi hệ thống: " + e.getMessage();
            model.setError(errorMessage);
            e.printStackTrace();
        }
    }
    
    /**
     * Converts request and response DTOs to presentation item
     */
    private AddElectricityBillItem convertToItem(OpenAddElectricityBillRequestDTO request, 
                                               AddElectricityBillResponseDTO response) {
        AddElectricityBillItem item = new AddElectricityBillItem();
        
        // Basic information
        item.billId = request.id;
        item.customerName = request.customerName;
        item.billDate = dateFormat.format(request.billDate);
        item.quantityKW = String.format("%.2f", request.quantityKW);
        item.unitPrice = String.format("%.2f", request.unitPrice);
        item.totalAmount = String.format("%.2f", response.totalAmount);
        item.statusMessage = response.message;
        
        // Set customer type specific information
        if (request.customerTypeId == 1) { // Vietnamese
            item.customerType = "Việt Nam";
            item.customerCategory = getCustomerCategoryDisplayName(request.customerCategoryId);
            item.quota = request.quota != null ? String.format("%.0f", request.quota) : "";
            item.nationality = "";
        } else if (request.customerTypeId == 2) { // Foreign
            item.customerType = "Nước ngoài";
            item.nationality = request.nationality != null ? request.nationality : "";
            item.customerCategory = "";
            item.quota = "";
        }
        
        return item;
    }
    
    /**
     * Maps customer category ID to display name
     */
    private String getCustomerCategoryDisplayName(Integer categoryId) {
        if (categoryId == null) return "";
        
        switch (categoryId) {
            case 1:
                return "Sinh hoạt";
            case 2:
                return "Kinh doanh";
            case 3:
                return "Sản xuất";
            default:
                return "Không xác định";
        }
    }
    
    /**
     * Resets the model to initial state
     */
    public void reset() {
        model.reset();
        model.notifySubscribers();
    }
}