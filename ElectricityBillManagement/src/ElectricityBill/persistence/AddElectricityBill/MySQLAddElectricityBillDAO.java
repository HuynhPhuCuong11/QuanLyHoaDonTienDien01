package ElectricityBill.persistence.AddElectricityBill;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ElectricityBill.persistence.ElectricityBillDTO;

/**
 * MySQL implementation of AddElectricityBillDAOGateway
 * Handles database operations for electricity bills using MySQL
 */
public class MySQLAddElectricityBillDAO implements AddElectricityBillDAOGateway {
    private Connection conn;
    
    // Database connection parameters
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Cuonghuynh2005#";
    private static final String URL = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
    
    /**
     * Constructor - establishes database connection
     */
    public MySQLAddElectricityBillDAO() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER_CLASS);
        conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        conn.setAutoCommit(true); // Set default auto commit
        System.out.println("Connected to MySQL database for Add Bill!");
    }
    
    @Override
    public boolean save(ElectricityBillDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("DTO không được để trống");
        }
        
        // Check if bill already exists
        if (checkBillExists(dto.id)) {
            throw new RuntimeException("Hóa đơn với mã " + dto.id + " đã tồn tại");
        }
        
        try {
            conn.setAutoCommit(false);
            
            // Insert into bill table
            boolean billInserted = insertBill(dto);
            
            if (billInserted) {
                // Insert customer specific data
                boolean customerInserted = insertCustomerSpecificData(dto);
                
                if (customerInserted) {
                    conn.commit();
                    System.out.println("Hóa đơn " + dto.id + " đã được lưu thành công");
                    return true;
                } else {
                    conn.rollback();
                    System.err.println("Lỗi khi lưu thông tin khách hàng cho hóa đơn " + dto.id);
                    return false;
                }
            } else {
                conn.rollback();
                System.err.println("Lỗi khi lưu thông tin cơ bản hóa đơn " + dto.id);
                return false;
            }
            
        } catch (SQLException e) {
            try {
                conn.rollback();
                System.err.println("Rollback transaction for bill " + dto.id);
            } catch (SQLException rollbackEx) {
                System.err.println("Error during rollback: " + rollbackEx.getMessage());
                rollbackEx.printStackTrace();
            }
            throw new RuntimeException("Lỗi khi lưu hóa đơn: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto commit: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    @Override
    public boolean checkBillExists(String billId) {
        if (billId == null || billId.trim().isEmpty()) {
            return false;
        }
        
        String sql = "SELECT COUNT(*) FROM bill WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, billId.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking bill existence: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi kiểm tra hóa đơn tồn tại: " + e.getMessage(), e);
        }
        return false;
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
    
    /**
     * Inserts basic bill information into the bill table
     */
    private boolean insertBill(ElectricityBillDTO dto) throws SQLException {
        String billSql = "INSERT INTO bill (id, customer_name, bill_date, customer_type_id, quantity, unit_price, total_amount) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement billStmt = conn.prepareStatement(billSql)) {
            billStmt.setString(1, dto.id);
            billStmt.setString(2, dto.customerName);
            billStmt.setDate(3, new java.sql.Date(dto.billDate.getTime()));
            billStmt.setInt(4, getCustomerTypeId(dto.customerType));
            billStmt.setDouble(5, dto.quantityKW);
            billStmt.setDouble(6, dto.unitPrice);
            billStmt.setDouble(7, dto.totalAmount);
            
            int result = billStmt.executeUpdate();
            System.out.println("Inserted bill record, affected rows: " + result);
            return result > 0;
        }
    }
    
    /**
     * Inserts customer specific data based on customer type
     */
    private boolean insertCustomerSpecificData(ElectricityBillDTO dto) throws SQLException {
        if ("VIETNAMESE".equals(dto.customerType)) {
            return insertVietnameseCustomer(dto);
        } else if ("FOREIGN".equals(dto.customerType)) {
            return insertForeignCustomer(dto);
        }
        throw new IllegalArgumentException("Invalid customer type: " + dto.customerType);
    }
    
    /**
     * Inserts Vietnamese customer specific data
     */
    private boolean insertVietnameseCustomer(ElectricityBillDTO dto) throws SQLException {
        if (dto.customerCategory == null || dto.quota == null) {
            throw new IllegalArgumentException("Vietnamese customer requires category and quota");
        }
        
        String sql = "INSERT INTO vietnamese_customer (bill_id, customer_category_id, quota) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dto.id);
            stmt.setInt(2, getCustomerCategoryId(dto.customerCategory));
            stmt.setDouble(3, dto.quota);
            
            int result = stmt.executeUpdate();
            System.out.println("Inserted Vietnamese customer record, affected rows: " + result);
            return result > 0;
        }
    }
    
    /**
     * Inserts Foreign customer specific data
     */
    private boolean insertForeignCustomer(ElectricityBillDTO dto) throws SQLException {
        if (dto.nationality == null || dto.nationality.trim().isEmpty()) {
            throw new IllegalArgumentException("Foreign customer requires nationality");
        }
        
        String sql = "INSERT INTO foreign_customer (bill_id, nationality) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dto.id);
            stmt.setString(2, dto.nationality);
            
            int result = stmt.executeUpdate();
            System.out.println("Inserted Foreign customer record, affected rows: " + result);
            return result > 0;
        }
    }
    
    /**
     * Maps customer type string to database ID
     */
    private int getCustomerTypeId(String customerType) {
        if (customerType == null) {
            throw new IllegalArgumentException("Customer type cannot be null");
        }
        
        switch (customerType) {
            case "VIETNAMESE":
                return 1;
            case "FOREIGN":
                return 2;
            default:
                throw new IllegalArgumentException("Invalid customer type: " + customerType);
        }
    }
    
    /**
     * Maps customer category string to database ID
     */
    private int getCustomerCategoryId(String categoryName) {
        if (categoryName == null) {
            throw new IllegalArgumentException("Customer category cannot be null");
        }
        
        switch (categoryName) {
            case "SINH_HOAT":
                return 1;
            case "KINH_DOANH":
                return 2;
            case "SAN_XUAT":
                return 3;
            default:
                throw new IllegalArgumentException("Invalid customer category: " + categoryName);
        }
    }
}