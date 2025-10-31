package ElectricityBill.business.OpenAddElectricityBill;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.persistence.OpenAddElectricityBillForm.CustomerCategoryDTO;
import ElectricityBill.persistence.OpenAddElectricityBillForm.CustomerTypeDTO;
import ElectricityBill.persistence.OpenAddElectricityBillForm.OpenAddElectricityBillFormDAOGateway;


public class OpenAddElectricityBillFormUseCase {
    private OpenAddElectricityBillFormDAOGateway daoGateway;
    
    public OpenAddElectricityBillFormUseCase(OpenAddElectricityBillFormDAOGateway daoGateway) {
        this.daoGateway = daoGateway;
    }
    
    public OpenAddElectricityBillFormDTO execute() {
         OpenAddElectricityBillFormDTO viewDTO = new OpenAddElectricityBillFormDTO();
        
        // Get customer types
        List<CustomerTypeDTO> customerTypeDTOs = daoGateway.getAllCustomerTypes();
        viewDTO.customerTypes = convertToCustomerTypes(customerTypeDTOs);
        
        // Get customer categories
        List<CustomerCategoryDTO> customerCategoryDTOs = daoGateway.getAllCustomerCategories();
        viewDTO.customerCategories = convertToCustomerCategories(customerCategoryDTOs);
        
        return viewDTO;
    }
    
    private List<CustomerType> convertToCustomerTypes(List<CustomerTypeDTO> dtos) {
        List<CustomerType> customerTypes = new ArrayList<>();
        for (CustomerTypeDTO dto : dtos) {
            String displayName = "VIETNAMESE".equals(dto.typeName) ? "Việt Nam" : "Nước ngoài";
            CustomerType customerType = new CustomerType(dto.id, dto.typeName, displayName);
            customerTypes.add(customerType);
        }
        return customerTypes;
    }
    
    private List<CustomerCategory> convertToCustomerCategories(List<CustomerCategoryDTO> dtos) {
        List<CustomerCategory> customerCategories = new ArrayList<>();
        for (CustomerCategoryDTO dto : dtos) {
            String displayName;
            switch (dto.categoryName) {
                case "SINH_HOAT":
                    displayName = "Sinh hoạt";
                    break;
                case "KINH_DOANH":
                    displayName = "Kinh doanh";
                    break;
                case "SAN_XUAT":
                    displayName = "Sản xuất";
                    break;
                default:
                    displayName = dto.categoryName;
            }
            CustomerCategory category = new CustomerCategory(dto.id, dto.categoryName, displayName);
            customerCategories.add(category);
        }
        return customerCategories;
    }
}