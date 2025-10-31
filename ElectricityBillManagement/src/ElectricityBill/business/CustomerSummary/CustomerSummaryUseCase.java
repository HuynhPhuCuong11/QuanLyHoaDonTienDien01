package ElectricityBill.business.CustomerSummary;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.persistence.CustomerSummary.CustomerSummaryDAOGateway;
import ElectricityBill.persistence.CustomerSummary.CustomerSummaryDTO;

public class CustomerSummaryUseCase {
    private CustomerSummaryDAOGateway daoGateway;
    
    public CustomerSummaryUseCase(CustomerSummaryDAOGateway daoGateway) {
        this.daoGateway = daoGateway;
    }
    
    public List<CustomerSummaryViewDTO> execute() {
        List<CustomerSummaryDTO> dtoList = daoGateway.getCustomerSummary();
        
        return this.convertToViewDTO(dtoList);
    }
    
    private List<CustomerSummaryViewDTO> convertToViewDTO(List<CustomerSummaryDTO> dtoList) {
        List<CustomerSummaryViewDTO> viewDTOs = new ArrayList<>();
        
        for (CustomerSummaryDTO dto : dtoList) {
            CustomerSummaryViewDTO viewDTO = new CustomerSummaryViewDTO();
            viewDTO.customerType = dto.customerType;
            viewDTO.customerCategory = dto.customerCategory;
            viewDTO.totalCount = dto.totalCount;
            viewDTO.totalAmount = dto.totalAmount;
            
            viewDTOs.add(viewDTO);
        }
        
        return viewDTOs;
    }
}