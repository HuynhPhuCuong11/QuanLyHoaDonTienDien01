package ElectricityBill.persistence.SearchBills;

import java.util.List;

public interface SearchElectricityBillDAOGateway {
    List<SearchElectricityBillDTO> searchBills(String keyword);
}