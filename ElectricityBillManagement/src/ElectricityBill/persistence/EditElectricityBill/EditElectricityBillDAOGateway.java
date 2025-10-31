package ElectricityBill.persistence.EditElectricityBill;

import ElectricityBill.persistence.ElectricityBillDTO;

public interface EditElectricityBillDAOGateway {
    boolean update(ElectricityBillDTO dto);
    boolean checkBillExists(String billId);
    void close();
}