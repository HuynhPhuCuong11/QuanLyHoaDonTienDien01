package ElectricityBill.presenstation.DeleteElectricityBill;

import ElectricityBill.business.DeleteElectricityBill.DeleteElectricityBillUseCase;
import ElectricityBill.business.DeleteElectricityBill.DeleteElectricityBillViewDTO;

public class DeleteElectricityBillFormController {
    private DeleteElectricityBillUseCase deleteUseCase;

    public DeleteElectricityBillFormController(DeleteElectricityBillUseCase deleteUseCase) {
        this.deleteUseCase = deleteUseCase;
    }

    /**
     * Thực hiện xóa hóa đơn trực tiếp không cần confirmation
     * @param billId Mã hóa đơn cần xóa
     * @return Kết quả xóa
     */
    public DeleteElectricityBillViewDTO deleteElectricityBill(String billId) {
        try {
            // Thực hiện xóa trực tiếp
            return deleteUseCase.execute(billId);
            
        } catch (Exception e) {
            // Tạo result lỗi nếu có exception
            DeleteElectricityBillViewDTO errorResult = new DeleteElectricityBillViewDTO();
            errorResult.billId = billId;
            errorResult.isDeleted = false;
            errorResult.errorMessage = "Lỗi không xác định: " + e.getMessage();
            errorResult.resultMessage = null;
            return errorResult;
        }
    }
}