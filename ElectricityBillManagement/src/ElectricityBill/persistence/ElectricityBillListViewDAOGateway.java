package ElectricityBill.persistence;

import java.util.List;

public interface ElectricityBillListViewDAOGateway {
	List<ElectricityBillDTO> getAll();
}
