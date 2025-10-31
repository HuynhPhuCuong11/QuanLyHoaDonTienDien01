package ElectricityBill.presenstation.SearchBills;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.SearchBills.SearchElectricityBillUseCase;
import ElectricityBill.business.SearchBills.SearchElectricityBillViewDTO;

public class SearchElectricityBillViewController {
    private SearchElectricityBillViewModel model;
    private SearchElectricityBillUseCase useCase;
    
    public SearchElectricityBillViewController(SearchElectricityBillViewModel model, 
                                              SearchElectricityBillUseCase useCase) {
        this.model = model;
        this.useCase = useCase;
    }
    
    public void execute(String keyword) {
        List<SearchElectricityBillViewDTO> viewDTOs = useCase.execute(keyword);
        List<SearchElectricityBillViewItem> items = this.convertToViewItems(viewDTOs);
        
        model.listItems = items;
        model.searchKeyword = keyword;
        model.notifySubscribers();
    }
    
    private List<SearchElectricityBillViewItem> convertToViewItems(List<SearchElectricityBillViewDTO> dtos) {
        List<SearchElectricityBillViewItem> items = new ArrayList<>();
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
        
        int stt = 1;
        for (SearchElectricityBillViewDTO dto : dtos) {
            SearchElectricityBillViewItem item = new SearchElectricityBillViewItem();
            
            item.stt = stt++;
            item.id = dto.id;
            item.customerName = dto.customerName;
            item.billDate = fmt.format(dto.billDate);
            item.customerType = dto.customerType;
            item.quantityKW = String.format("%.2f", dto.quantityKW);
            item.unitPrice = String.format("%.2f", dto.unitPrice);
            item.totalAmount = String.format("%.2f", dto.totalAmount);
            
            if ("Việt Nam".equals(dto.customerType)) {
                item.additionalInfo = dto.customerCategory + " (ĐM: " + String.format("%.0f", dto.quota) + ")";
            } else {
                item.additionalInfo = dto.nationality;
            }
            
            items.add(item);
        }
        
        return items;
    }
}