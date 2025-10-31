package ElectricityBill.presenstation.OpenAddElectricityBillForm;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.OpenAddElectricityBill.CustomerCategory;
import ElectricityBill.business.OpenAddElectricityBill.CustomerType;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillFormDTO;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillFormUseCase;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillFormUseCaseFactory;

/**
 * Controller for handling the OpenAddElectricityBillForm operations
 * Uses factory pattern to create use cases and manages the interaction
 * between the view model and business logic
 */
public class OpenAddElectricityBillFormController {
    private OpenAddElectricityBillFormModel model;
    
    public OpenAddElectricityBillFormController(OpenAddElectricityBillFormModel model) {
        this.model = model;
    }
    
    /**
     * Execute the use case to load form data (customer types and categories)
     * Uses factory to create the use case instance
     */
    public void execute() throws Exception {
        try {
            // Use factory to create the use case
            OpenAddElectricityBillFormUseCase useCase = OpenAddElectricityBillFormUseCaseFactory.create();
            
            // Execute business logic
            OpenAddElectricityBillFormDTO dto = useCase.execute();
            
            // Convert to presentation models
            model.customerTypes = convertToCustomerTypeItems(dto.customerTypes);
            model.customerCategories = convertToCustomerCategoryItems(dto.customerCategories);
            
            // Notify subscribers (views) of the update
            model.notifySubscribers();
            
        } catch (Exception e) {
            // Re-throw exception to be handled by the calling layer
            throw new Exception("Failed to load form data: " + e.getMessage(), e);
        }
    }
    
    /**
     * Convert business CustomerType objects to presentation CustomerTypeItem objects
     */
    private List<CustomerTypeItem> convertToCustomerTypeItems(List<CustomerType> customerTypes) {
        List<CustomerTypeItem> items = new ArrayList<>();
        for (CustomerType type : customerTypes) {
            CustomerTypeItem item = new CustomerTypeItem();
            item.id = String.valueOf(type.getId());
            item.typeName = type.getTypeName();
            item.displayName = type.getDisplayName();
            items.add(item);
        }
        return items;
    }
    
    /**
     * Convert business CustomerCategory objects to presentation CustomerCategoryItem objects
     */
    private List<CustomerCategoryItem> convertToCustomerCategoryItems(List<CustomerCategory> customerCategories) {
        List<CustomerCategoryItem> items = new ArrayList<>();
        for (CustomerCategory category : customerCategories) {
            CustomerCategoryItem item = new CustomerCategoryItem();
            item.id = String.valueOf(category.getId());
            item.categoryName = category.getCategoryName();
            item.displayName = category.getDisplayName();
            items.add(item);
        }
        return items;
    }
}