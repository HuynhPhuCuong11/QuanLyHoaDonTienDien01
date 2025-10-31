package ElectricityBill.persistence.CustomerSummary;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySQLCustomerSummaryDAO implements CustomerSummaryDAOGateway {
    private Connection conn;

    public MySQLCustomerSummaryDAO() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String username = "root";
        String password = "Cuonghuynh2005#";
        String url = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
        conn = DriverManager.getConnection(url, username, password);
        System.out.println("Connected to MySQL database!");
    }
    
    @Override
    public List<CustomerSummaryDTO> getCustomerSummary() {
        List<CustomerSummaryDTO> list = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT ct.type_name as customer_type, " +
                    "COALESCE(cc.category_name, 'N/A') as customer_category, " +
                    "COUNT(*) as total_count, " +
                    "SUM(b.total_amount) as total_amount " +
                    "FROM bill b " +
                    "INNER JOIN customer_type ct ON b.customer_type_id = ct.id " +
                    "LEFT JOIN vietnamese_customer vc ON b.id = vc.bill_id " +
                    "LEFT JOIN customer_category cc ON vc.customer_category_id = cc.id " +
                    "GROUP BY ct.type_name, cc.category_name " +
                    "ORDER BY ct.type_name, cc.category_name";
        
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                CustomerSummaryDTO dto = new CustomerSummaryDTO();
                dto.customerType = rs.getString("customer_type");
                dto.customerCategory = rs.getString("customer_category");
                dto.totalCount = rs.getInt("total_count");
                dto.totalAmount = rs.getDouble("total_amount");
                
                list.add(dto);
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
        
        return list;
    }
    
    public static void main(String[] args) {
        try {
            MySQLCustomerSummaryDAO dao = new MySQLCustomerSummaryDAO();
            List<CustomerSummaryDTO> results = dao.getCustomerSummary();
            System.out.println("Customer Summary:");
            for (CustomerSummaryDTO dto : results) {
                System.out.println("Type: " + dto.customerType + 
                                 ", Category: " + dto.customerCategory + 
                                 ", Count: " + dto.totalCount + 
                                 ", Total Amount: " + dto.totalAmount);
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}