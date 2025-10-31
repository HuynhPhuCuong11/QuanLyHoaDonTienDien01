package ElectricityBill.business.OpenAddElectricityBill;

import java.sql.SQLException;

import ElectricityBill.persistence.OpenAddElectricityBillForm.MySQLOpenAddElectricityBillFormDAO;
import ElectricityBill.persistence.OpenAddElectricityBillForm.OpenAddElectricityBillFormDAOGateway;

/**
 * Factory class for creating OpenAddElectricityBillFormUseCase instances
 * This factory encapsulates the creation logic and dependency injection
 * for the OpenAddElectricityBillForm use case
 */
public class OpenAddElectricityBillFormUseCaseFactory {
    
    /**
     * Creates a new instance of OpenAddElectricityBillFormUseCase
     * with MySQL database implementation
     * 
     * @return OpenAddElectricityBillFormUseCase instance
     * @throws ClassNotFoundException if MySQL driver is not found
     * @throws SQLException if database connection fails
     */
    public static OpenAddElectricityBillFormUseCase create() throws ClassNotFoundException, SQLException {
        // Create DAO implementation
        OpenAddElectricityBillFormDAOGateway daoGateway = new MySQLOpenAddElectricityBillFormDAO();
        
        // Create and return use case with injected DAO
        return new OpenAddElectricityBillFormUseCase(daoGateway);
    }
    
    /**
     * Creates a new instance of OpenAddElectricityBillFormUseCase
     * with custom DAO implementation (for testing or different database types)
     * 
     * @param daoGateway Custom DAO implementation
     * @return OpenAddElectricityBillFormUseCase instance
     */
    public static OpenAddElectricityBillFormUseCase create(OpenAddElectricityBillFormDAOGateway daoGateway) {
        return new OpenAddElectricityBillFormUseCase(daoGateway);
    }
}