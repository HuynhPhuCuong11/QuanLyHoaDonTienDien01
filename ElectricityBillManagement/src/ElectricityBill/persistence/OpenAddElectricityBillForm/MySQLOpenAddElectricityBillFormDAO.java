package ElectricityBill.persistence.OpenAddElectricityBillForm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySQLOpenAddElectricityBillFormDAO implements OpenAddElectricityBillFormDAOGateway {
    private Connection conn;

    public MySQLOpenAddElectricityBillFormDAO() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String username = "root";
        String password = "Cuonghuynh2005#";
        String url = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
        conn = DriverManager.getConnection(url, username, password);
        System.out.println("Connected to MySQL database for Open Add Form!");
    }

    public List<CustomerTypeDTO> getAllCustomerTypes() {
        List<CustomerTypeDTO> list = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT id, type_name FROM customer_type ORDER BY id";
        
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                CustomerTypeDTO dto = new CustomerTypeDTO();
                dto.id = rs.getInt("id");
                dto.typeName = rs.getString("type_name");
                list.add(dto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return list;
    }

    @Override
    public List<CustomerCategoryDTO> getAllCustomerCategories() {
        List<CustomerCategoryDTO> list = new ArrayList<>();
        Statement stmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT id, category_name FROM customer_category ORDER BY id";
        
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                CustomerCategoryDTO dto = new CustomerCategoryDTO();
                dto.id = rs.getInt("id");
                dto.categoryName = rs.getString("category_name");
                list.add(dto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return list;
    }
    
    public void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}