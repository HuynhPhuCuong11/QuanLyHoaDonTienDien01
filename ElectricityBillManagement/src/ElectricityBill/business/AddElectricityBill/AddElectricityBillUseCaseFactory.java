package ElectricityBill.business.AddElectricityBill;

import java.sql.SQLException;

import ElectricityBill.persistence.AddElectricityBill.AddElectricityBillDAOGateway;
import ElectricityBill.persistence.AddElectricityBill.MySQLAddElectricityBillDAO;

/**
 * Factory class for creating AddElectricityBillUseCase instances
 * This factory encapsulates the creation logic and dependency injection
 * for the AddElectricityBill use case
 */
public class AddElectricityBillUseCaseFactory {
    
    /**
     * Creates a new instance of AddElectricityBillUseCase
     * with MySQL database implementation
     * 
     * @return AddElectricityBillUseCase instance
     * @throws ClassNotFoundException if MySQL driver is not found
     * @throws SQLException if database connection fails
     */
    public static AddElectricityBillUseCase create() throws ClassNotFoundException, SQLException {
        // Create DAO implementation
        AddElectricityBillDAOGateway daoGateway = new MySQLAddElectricityBillDAO();
        
        // Create and return use case with injected DAO
        return new AddElectricityBillUseCase(daoGateway);
    }
    
    /**
     * Creates a new instance of AddElectricityBillUseCase
     * with custom DAO implementation (for testing or different database types)
     * 
     * @param daoGateway Custom DAO implementation
     * @return AddElectricityBillUseCase instance
     */
    public static AddElectricityBillUseCase create(AddElectricityBillDAOGateway daoGateway) {
        return new AddElectricityBillUseCase(daoGateway);
    }
}