package ElectricityBill.presenstation.ForeignCustomerAverage;

import ElectricityBill.business.ForeignCustomerAverage.ForeignCustomerAverageCalculationUseCase;
import ElectricityBill.business.ForeignCustomerAverage.ForeignCustomerAverageViewDTO;

public class ForeignCustomerAverageViewController {
    private ForeignCustomerAverageViewModel model;
    private ForeignCustomerAverageCalculationUseCase useCase;
    
    public ForeignCustomerAverageViewController(ForeignCustomerAverageViewModel model, 
                                               ForeignCustomerAverageCalculationUseCase useCase) {
        this.model = model;
        this.useCase = useCase;
    }
    
    public void execute() {
        try {
            ForeignCustomerAverageViewDTO viewDTO = useCase.execute();
            ForeignCustomerAverageViewItem item = this.convertToViewItem(viewDTO);
            
            model.viewItem = item;
            model.notifySubscribers();
            
        } catch (Exception e) {
            // Handle error - create empty item with error message
            ForeignCustomerAverageViewItem errorItem = new ForeignCustomerAverageViewItem();
            errorItem.totalCustomers = "0";
            errorItem.totalAmount = "0.00";
            errorItem.averageAmount = "0.00";
            errorItem.formattedTotalAmount = "Lỗi: " + e.getMessage();
            errorItem.formattedAverageAmount = "Lỗi: " + e.getMessage();
            
            model.viewItem = errorItem;
            model.notifySubscribers();
            
            e.printStackTrace();
        }
    }
    
    private ForeignCustomerAverageViewItem convertToViewItem(ForeignCustomerAverageViewDTO dto) {
        ForeignCustomerAverageViewItem item = new ForeignCustomerAverageViewItem();
        
        item.totalCustomers = String.valueOf(dto.totalCustomers);
        item.totalAmount = String.format("%.2f", dto.totalAmount);
        item.averageAmount = String.format("%.2f", dto.averageAmount);
        item.formattedTotalAmount = String.format("%,.2f VND", dto.totalAmount);
        item.formattedAverageAmount = String.format("%,.2f VND", dto.averageAmount);
        
        return item;
    }
}