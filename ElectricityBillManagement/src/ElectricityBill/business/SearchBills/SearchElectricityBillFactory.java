package ElectricityBill.business.SearchBills;

import java.sql.SQLException;

import ElectricityBill.persistence.SearchBills.MySQLSearchElectricityBillDAO;

public class SearchElectricityBillFactory {
    
    public static SearchElectricityBillUseCase createUseCase() 
            throws ClassNotFoundException, SQLException {
        MySQLSearchElectricityBillDAO dao = new MySQLSearchElectricityBillDAO();
        return new SearchElectricityBillUseCase(dao);
    }
}