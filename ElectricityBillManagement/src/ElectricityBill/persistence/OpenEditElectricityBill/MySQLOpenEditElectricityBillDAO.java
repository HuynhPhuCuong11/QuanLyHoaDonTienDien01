package ElectricityBill.persistence.OpenEditElectricityBill;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ElectricityBill.persistence.ElectricityBillDTO;

/**
 * MySQL implementation of OpenEditElectricityBillDAOGateway
 * Handles database operations for retrieving bill data for editing
 */
public class MySQLOpenEditElectricityBillDAO implements OpenEditElectricityBillDAOGateway {
    private Connection conn;
    
    // Database connection parameters
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Cuonghuynh2005#";
    private static final String URL = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
    
    /**
     * Constructor - establishes database connection
     */
    public MySQLOpenEditElectricityBillDAO() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER_CLASS);
        conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        System.out.println("Connected to MySQL database for Open Edit Bill!");
    }
    
    @Override
    public ElectricityBillDTO getBillById(String billId) {
        if (billId == null || billId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill ID không được để trống");
        }
        
        String sql = "SELECT b.*, ct.type_name as customer_type, " +
                    "cc.category_name as customer_category, vc.quota, fc.nationality " +
                    "FROM bill b " +
                    "INNER JOIN customer_type ct ON b.customer_type_id = ct.id " +
                    "LEFT JOIN vietnamese_customer vc ON b.id = vc.bill_id " +
                    "LEFT JOIN customer_category cc ON vc.customer_category_id = cc.id " +
                    "LEFT JOIN foreign_customer fc ON b.id = fc.bill_id " +
                    "WHERE b.id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, billId.trim());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ElectricityBillDTO dto = new ElectricityBillDTO();
                    dto.id = rs.getString("id");
                    dto.customerName = rs.getString("customer_name");
                    dto.billDate = rs.getDate("bill_date");
                    dto.customerType = rs.getString("customer_type");
                    dto.quantityKW = rs.getDouble("quantity");
                    dto.unitPrice = rs.getDouble("unit_price");
                    dto.totalAmount = rs.getDouble("total_amount");
                    dto.customerCategory = rs.getString("customer_category");
                    dto.quota = rs.getObject("quota") != null ? rs.getDouble("quota") : null;
                    dto.nationality = rs.getString("nationality");
                    
                    System.out.println("Retrieved bill: " + dto.id);
                    return dto;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving bill: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi lấy dữ liệu hóa đơn: " + e.getMessage(), e);
        }
        
        return null; // Bill not found
    }
    
    @Override
    public void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Database connection closed!");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
}