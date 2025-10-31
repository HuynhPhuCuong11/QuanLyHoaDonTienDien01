package ElectricityBill.business.DeleteElectricityBill;

import ElectricityBill.persistence.DeleteElectricityBill.DeleteElectricityBillDTO;

public class DeleteElectricityBillFactory {
    
    public static DeleteElectricityBillViewDTO createDeleteResult(DeleteElectricityBillDTO dto) {
        if (dto == null) {
            return createErrorResult("Không có dữ liệu trả về từ hệ thống");
        }
        
        DeleteElectricityBillViewDTO viewDTO = new DeleteElectricityBillViewDTO();
        viewDTO.billId = dto.id;
        viewDTO.isDeleted = dto.isDeleted;
        viewDTO.customerName = dto.customerName;
        viewDTO.billDate = dto.billDate;
        viewDTO.customerType = dto.customerType;
        viewDTO.quantityKW = dto.quantityKW;
        viewDTO.unitPrice = dto.unitPrice;
        viewDTO.totalAmount = dto.totalAmount;
        viewDTO.additionalInfo = dto.additionalInfo;
        
        if (dto.isDeleted) {
            viewDTO.resultMessage = String.format("Đã xóa thành công hóa đơn '%s'", dto.id);
            viewDTO.errorMessage = null;
        } else {
            viewDTO.errorMessage = dto.errorMessage != null ? 
                dto.errorMessage : "Không thể xóa hóa đơn";
            viewDTO.resultMessage = null;
        }
        
        return viewDTO;
    }
    
    public static DeleteElectricityBillViewDTO createErrorResult(String errorMessage) {
        DeleteElectricityBillViewDTO viewDTO = new DeleteElectricityBillViewDTO();
        viewDTO.isDeleted = false;
        viewDTO.errorMessage = errorMessage;
        viewDTO.resultMessage = null;
        return viewDTO;
    }
    
    public static DeleteElectricityBillViewDTO createValidationError(String billId) {
        DeleteElectricityBillViewDTO viewDTO = new DeleteElectricityBillViewDTO();
        viewDTO.billId = billId;
        viewDTO.isDeleted = false;
        viewDTO.errorMessage = "Mã hóa đơn không hợp lệ";
        viewDTO.resultMessage = null;
        return viewDTO;
    }
    
    public static DeleteElectricityBillViewDTO createNotFoundError(String billId) {
        DeleteElectricityBillViewDTO viewDTO = new DeleteElectricityBillViewDTO();
        viewDTO.billId = billId;
        viewDTO.isDeleted = false;
        viewDTO.errorMessage = String.format("Không tìm thấy hóa đơn có mã '%s'", billId);
        viewDTO.resultMessage = null;
        return viewDTO;
    }
}