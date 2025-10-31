package ElectricityBill.persistence.CustomerSummary;

import java.util.List;

public interface CustomerSummaryDAOGateway {
    List<CustomerSummaryDTO> getCustomerSummary();
}