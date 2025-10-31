package ElectricityBill.presenstation.MonthFilter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.ElectricityBillViewDTO;
import ElectricityBill.business.MonthFilter.ElectricityBillMonthFilterResult;
import ElectricityBill.business.MonthFilter.ElectricityBillMonthFilterUseCase;

public class ElectricityBillMonthFilterController {
    private ElectricityBillMonthFilterUseCase useCase;
    private ElectricityBillMonthFilterViewModel model;
    
    public ElectricityBillMonthFilterController(ElectricityBillMonthFilterUseCase useCase, 
                                              ElectricityBillMonthFilterViewModel model) {
        this.useCase = useCase;
        this.model = model;
    }
    
    /**
     * Thực thi lọc hóa đơn theo tháng
     * @param month Tháng (1-12)
     * @param year Năm
     */
    public void execute(int month, int year) {
        try {
            // Gọi use case để lấy dữ liệu
            ElectricityBillMonthFilterResult result = useCase.execute(month, year);
            
            // Chuyển đổi sang presentation format
            List<ElectricityBillMonthFilterViewItem> presentationItems = convertToPresentation(result.billList, month, year);
            
            // Cập nhật model
            model.month = month;
            model.year = year;
            model.listItem = presentationItems;
            model.totalBills = result.totalBills;
            model.totalAmount = result.totalAmount;
            model.averageAmount = result.averageAmount;
            model.success = result.success;
            model.message = result.message;
            
            // Thông báo cho các subscriber
            model.notifySubscribers();
            
        } catch (IllegalArgumentException e) {
            // Xử lý lỗi validation
            model.success = false;
            model.message = "Lỗi: " + e.getMessage();
            model.listItem = new ArrayList<>();
            model.totalBills = 0;
            model.totalAmount = 0.0;
            model.averageAmount = 0.0;
            model.notifySubscribers();
        } catch (Exception e) {
            // Xử lý các lỗi khác
            model.success = false;
            model.message = "Đã xảy ra lỗi khi lọc dữ liệu: " + e.getMessage();
            model.listItem = new ArrayList<>();
            model.totalBills = 0;
            model.totalAmount = 0.0;
            model.averageAmount = 0.0;
            model.notifySubscribers();
            e.printStackTrace();
        }
    }
    
    private List<ElectricityBillMonthFilterViewItem> convertToPresentation(List<ElectricityBillViewDTO> dtoList, int month, int year) {
        List<ElectricityBillMonthFilterViewItem> presentationList = new ArrayList<>();
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        
        int stt = 1;
        for (ElectricityBillViewDTO dto : dtoList) {
            ElectricityBillMonthFilterViewItem item = new ElectricityBillMonthFilterViewItem();
            item.stt = stt++;
            item.id = dto.id;
            item.customerName = dto.customerName;
            item.billDate = fmt.format(dto.billDate);
            item.customerType = dto.customerType;
            item.quantityKW = String.format("%.2f", dto.quantityKW);
            item.unitPrice = String.format("%.2f", dto.unitPrice);
            item.totalAmount = String.format("%.2f", dto.totalAmount);
            item.month = month;
            item.year = year;
            item.monthYearDisplay = month + "/" + year;
            
            // Tạo thông tin bổ sung
            if ("Việt Nam".equals(dto.customerType)) {
                item.additionalInfo = dto.customerCategory + " (ĐM: " + String.format("%.0f", dto.quota) + ")";
            } else {
                item.additionalInfo = dto.nationality;
            }
            
            presentationList.add(item);
        }
        
        return presentationList;
    }
}