package ElectricityBill.persistence.OpenEditElectricityBill;

import ElectricityBill.persistence.ElectricityBillDTO;

public interface OpenEditElectricityBillDAOGateway {
    ElectricityBillDTO getBillById(String billId);
    void close();
}