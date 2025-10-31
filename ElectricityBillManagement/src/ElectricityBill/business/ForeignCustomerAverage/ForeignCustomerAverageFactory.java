package ElectricityBill.business.ForeignCustomerAverage;

import java.sql.SQLException;

import ElectricityBill.persistence.ForeignCustomerAverage.MySQLForeignCustomerAverageDAO;

public class ForeignCustomerAverageFactory {
    
    public static ForeignCustomerAverageCalculationUseCase createUseCase() 
            throws ClassNotFoundException, SQLException {
        MySQLForeignCustomerAverageDAO dao = new MySQLForeignCustomerAverageDAO();
        return new ForeignCustomerAverageCalculationUseCase(dao);
    }
}