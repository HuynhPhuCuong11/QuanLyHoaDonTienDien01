package ElectricityBill.business.CustomerSummary;

import java.sql.SQLException;

import ElectricityBill.persistence.CustomerSummary.MySQLCustomerSummaryDAO;

public class CustomerSummaryFactory {
    
    public static CustomerSummaryUseCase createUseCase() 
            throws ClassNotFoundException, SQLException {
        MySQLCustomerSummaryDAO dao = new MySQLCustomerSummaryDAO();
        return new CustomerSummaryUseCase(dao);
    }
}