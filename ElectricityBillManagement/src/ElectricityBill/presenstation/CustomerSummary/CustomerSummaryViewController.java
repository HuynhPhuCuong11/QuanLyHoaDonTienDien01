package ElectricityBill.presenstation.CustomerSummary;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.CustomerSummary.CustomerSummaryUseCase;
import ElectricityBill.business.CustomerSummary.CustomerSummaryViewDTO;

public class CustomerSummaryViewController {
    private CustomerSummaryViewModel model;
    private CustomerSummaryUseCase useCase;
    
    public CustomerSummaryViewController(CustomerSummaryViewModel model, 
                                       CustomerSummaryUseCase useCase) {
        this.model = model;
        this.useCase = useCase;
    }
    
    public void execute() {
        List<CustomerSummaryViewDTO> viewDTOs = useCase.execute();
        List<CustomerSummaryViewItem> items = this.convertToViewItems(viewDTOs);
        
        model.listItems = items;
        model.notifySubscribers();
    }
    
    private List<CustomerSummaryViewItem> convertToViewItems(List<CustomerSummaryViewDTO> dtos) {
        List<CustomerSummaryViewItem> items = new ArrayList<>();
        
        int stt = 1;
        for (CustomerSummaryViewDTO dto : dtos) {
            CustomerSummaryViewItem item = new CustomerSummaryViewItem();
            
            item.stt = stt++;
            item.customerType = getCustomerTypeDisplayName(dto.customerType);
            item.customerCategory = getCategoryDisplayName(dto.customerCategory);
            item.totalCount = String.valueOf(dto.totalCount);
            item.totalAmount = String.format("%.2f", dto.totalAmount);
            item.formattedTotalAmount = String.format("%,.2f VND", dto.totalAmount);
            
            items.add(item);
        }
        
        return items;
    }
    
    private String getCustomerTypeDisplayName(String customerType) {
        if ("VIETNAMESE".equalsIgnoreCase(customerType)) {
            return "Việt Nam";
        } else if ("FOREIGN".equalsIgnoreCase(customerType)) {
            return "Nước ngoài";
        }
        return customerType;
    }
    
    private String getCategoryDisplayName(String category) {
        if (category == null || "N/A".equals(category)) {
            return "N/A";
        }
        
        switch (category.toUpperCase()) {
            case "SINH_HOAT":
                return "Sinh hoạt";
            case "KINH_DOANH":
                return "Kinh doanh";
            case "SAN_XUAT":
                return "Sản xuất";
            default:
                return category;
        }
    }
}