package ElectricityBill.persistence.OpenAddElectricityBillForm;

import java.util.List;

public interface OpenAddElectricityBillFormDAOGateway {
    List<CustomerTypeDTO> getAllCustomerTypes();
    List<CustomerCategoryDTO> getAllCustomerCategories();
}