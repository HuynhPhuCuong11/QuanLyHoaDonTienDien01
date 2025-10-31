package ElectricityBill.business.ForeignCustomerAverage;

import ElectricityBill.persistence.ForeignCustomerAverage.ForeignCustomerAverageDAOGateway;
import ElectricityBill.persistence.ForeignCustomerAverage.ForeignCustomerAverageDTO;

public class ForeignCustomerAverageCalculationUseCase {
    private ForeignCustomerAverageDAOGateway daoGateway;
    
    public ForeignCustomerAverageCalculationUseCase(ForeignCustomerAverageDAOGateway daoGateway) {
        this.daoGateway = daoGateway;
    }
    
    public ForeignCustomerAverageViewDTO execute() {
        ForeignCustomerAverageDTO dto = daoGateway.getForeignCustomerAverage();
        
        return this.convertToViewDTO(dto);
    }
    
    private ForeignCustomerAverageViewDTO convertToViewDTO(ForeignCustomerAverageDTO dto) {
        ForeignCustomerAverageViewDTO viewDTO = new ForeignCustomerAverageViewDTO();
        viewDTO.totalCustomers = dto.totalCustomers;
        viewDTO.totalAmount = dto.totalAmount;
        viewDTO.averageAmount = dto.averageAmount;
        
        return viewDTO;
    }
}