package ElectricityBill.persistence.AddElectricityBill;

import ElectricityBill.persistence.ElectricityBillDTO;

public interface AddElectricityBillDAOGateway {
    boolean save(ElectricityBillDTO dto);
    boolean checkBillExists(String billId);
    void close();
}