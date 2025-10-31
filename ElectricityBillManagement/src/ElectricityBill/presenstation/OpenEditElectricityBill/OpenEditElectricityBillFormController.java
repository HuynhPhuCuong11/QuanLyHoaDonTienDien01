package ElectricityBill.presenstation.OpenEditElectricityBill;

import ElectricityBill.business.OpenEditElectricityBill.OpenEditElectricityBillResponseDTO;
import ElectricityBill.business.OpenEditElectricityBill.OpenEditElectricityBillUseCase;

/**
 * Controller for opening the edit electricity bill form
 * Handles retrieving existing bill data for editing
 */
public class OpenEditElectricityBillFormController {
    private OpenEditElectricityBillUseCase openEditUseCase;
    private OpenEditElectricityBillFormModel model;
    
    public OpenEditElectricityBillFormController(OpenEditElectricityBillUseCase openEditUseCase,
                                                OpenEditElectricityBillFormModel model) {
        this.openEditUseCase = openEditUseCase;
        this.model = model;
    }
    
    /**
     * Execute the open edit form use case
     * @param billId The ID of the bill to edit
     */
    public void execute(String billId) {
        // Set loading state
        model.setLoading(true);
        
        try {
            // Execute use case to get bill data
            OpenEditElectricityBillResponseDTO response = openEditUseCase.execute(billId);
            
            if (response.success) {
                // Set bill data in model
                model.setBillData(response.billData);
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
}