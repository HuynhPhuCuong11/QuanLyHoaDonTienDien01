package ElectricityBill.persistence.ForeignCustomerAverage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MySQLForeignCustomerAverageDAO implements ForeignCustomerAverageDAOGateway {
    private Connection conn;

    public MySQLForeignCustomerAverageDAO() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String username = "root";
        String password = "Cuonghuynh2005#";
        String url = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
        conn = DriverManager.getConnection(url, username, password);
        System.out.println("Connected to MySQL database!");
    }
    
    @Override
    public ForeignCustomerAverageDTO getForeignCustomerAverage() {
        ForeignCustomerAverageDTO dto = new ForeignCustomerAverageDTO();
        Statement stmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT COUNT(*) as total_customers, " +
                    "SUM(b.total_amount) as total_amount, " +
                    "AVG(b.total_amount) as average_amount " +
                    "FROM bill b " +
                    "INNER JOIN customer_type ct ON b.customer_type_id = ct.id " +
                    "WHERE ct.type_name = 'FOREIGN'";
        
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                dto.totalCustomers = rs.getInt("total_customers");
                dto.totalAmount = rs.getDouble("total_amount");
                dto.averageAmount = rs.getDouble("average_amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return dto;
    }
    
    public static void main(String[] args) {
        try {
            MySQLForeignCustomerAverageDAO dao = new MySQLForeignCustomerAverageDAO();
            ForeignCustomerAverageDTO result = dao.getForeignCustomerAverage();
            System.out.println("Total Foreign Customers: " + result.totalCustomers);
            System.out.println("Total Amount: " + result.totalAmount);
            System.out.println("Average Amount: " + result.averageAmount);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}