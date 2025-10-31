package ElectricityBill.persistence.DeleteElectricityBill;

public interface DeleteElectricityBillDAOGateway {
    DeleteElectricityBillDTO delete(String billId);
}