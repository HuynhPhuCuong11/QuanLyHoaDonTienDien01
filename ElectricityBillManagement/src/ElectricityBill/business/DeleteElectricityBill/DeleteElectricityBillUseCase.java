package ElectricityBill.business.DeleteElectricityBill;

import ElectricityBill.persistence.DeleteElectricityBill.DeleteElectricityBillDAOGateway;
import ElectricityBill.persistence.DeleteElectricityBill.DeleteElectricityBillDTO;

public class DeleteElectricityBillUseCase {
    private DeleteElectricityBillDAOGateway deleteDAO;

    public DeleteElectricityBillUseCase(DeleteElectricityBillDAOGateway deleteDAO) {
        this.deleteDAO = deleteDAO;
    }

    public DeleteElectricityBillViewDTO execute(String billId) {
        // Validation
        if (billId == null || billId.trim().isEmpty()) {
            return DeleteElectricityBillFactory.createValidationError(billId);
        }
        
        try {
            // Xóa trực tiếp không cần xác nhận
            DeleteElectricityBillDTO persistenceResult = deleteDAO.delete(billId.trim());
            
            // Convert to business DTO using factory
            return DeleteElectricityBillFactory.createDeleteResult(persistenceResult);
            
        } catch (Exception e) {
            return DeleteElectricityBillFactory.createErrorResult("Lỗi hệ thống: " + e.getMessage());
        }
    }
}