package ElectricityBill.persistence.EditElectricityBill;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ElectricityBill.persistence.ElectricityBillDTO;

/**
 * MySQL implementation of EditElectricityBillDAOGateway
 * Handles database operations for updating electricity bills using MySQL
 */
public class MySQLEditElectricityBillDAO implements EditElectricityBillDAOGateway {
    private Connection conn;
    
    // Database connection parameters
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Cuonghuynh2005#";
    private static final String URL = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
    
    /**
     * Constructor - establishes database connection
     */
    public MySQLEditElectricityBillDAO() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER_CLASS);
        conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        conn.setAutoCommit(true); // Set default auto commit
        System.out.println("Connected to MySQL database for Edit Bill!");
    }
    
    @Override
    public boolean update(ElectricityBillDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("DTO không được để trống");
        }
        
        // Check if bill exists
        if (!checkBillExists(dto.id)) {
            throw new RuntimeException("Hóa đơn với mã " + dto.id + " không tồn tại");
        }
        
        try {
            conn.setAutoCommit(false);
            
            // Update bill table
            boolean billUpdated = updateBill(dto);
            
            if (billUpdated) {
                // Update customer specific data
                boolean customerUpdated = updateCustomerSpecificData(dto);
                
                if (customerUpdated) {
                    conn.commit();
                    System.out.println("Hóa đơn " + dto.id + " đã được cập nhật thành công");
                    return true;
                } else {
                    conn.rollback();
                    System.err.println("Lỗi khi cập nhật thông tin khách hàng cho hóa đơn " + dto.id);
                    return false;
                }
            } else {
                conn.rollback();
                System.err.println("Lỗi khi cập nhật thông tin cơ bản hóa đơn " + dto.id);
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
            throw new RuntimeException("Lỗi khi cập nhật hóa đơn: " + e.getMessage(), e);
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
     * Updates basic bill information in the bill table
     */
    private boolean updateBill(ElectricityBillDTO dto) throws SQLException {
        String billSql = "UPDATE bill SET customer_name = ?, bill_date = ?, customer_type_id = ?, " +
                        "quantity = ?, unit_price = ?, total_amount = ? WHERE id = ?";
        
        try (PreparedStatement billStmt = conn.prepareStatement(billSql)) {
            billStmt.setString(1, dto.customerName);
            billStmt.setDate(2, new java.sql.Date(dto.billDate.getTime()));
            billStmt.setInt(3, getCustomerTypeId(dto.customerType));
            billStmt.setDouble(4, dto.quantityKW);
            billStmt.setDouble(5, dto.unitPrice);
            billStmt.setDouble(6, dto.totalAmount);
            billStmt.setString(7, dto.id);
            
            int result = billStmt.executeUpdate();
            System.out.println("Updated bill record, affected rows: " + result);
            return result > 0;
        }
    }
    
    /**
     * Updates customer specific data based on customer type
     */
    private boolean updateCustomerSpecificData(ElectricityBillDTO dto) throws SQLException {
        if ("VIETNAMESE".equals(dto.customerType)) {
            return updateVietnameseCustomer(dto);
        } else if ("FOREIGN".equals(dto.customerType)) {
            return updateForeignCustomer(dto);
        }
        throw new IllegalArgumentException("Invalid customer type: " + dto.customerType);
    }
    
    /**
     * Updates Vietnamese customer specific data
     */
    private boolean updateVietnameseCustomer(ElectricityBillDTO dto) throws SQLException {
        if (dto.customerCategory == null || dto.quota == null) {
            throw new IllegalArgumentException("Vietnamese customer requires category and quota");
        }
        
        // First, delete any existing foreign customer record
        deleteForeignCustomerRecord(dto.id);
        
        // Check if vietnamese customer record exists
        String checkSql = "SELECT COUNT(*) FROM vietnamese_customer WHERE bill_id = ?";
        boolean recordExists = false;
        
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, dto.id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    recordExists = rs.getInt(1) > 0;
                }
            }
        }
        
        String sql;
        if (recordExists) {
            // Update existing record
            sql = "UPDATE vietnamese_customer SET customer_category_id = ?, quota = ? WHERE bill_id = ?";
        } else {
            // Insert new record
            sql = "INSERT INTO vietnamese_customer (customer_category_id, quota, bill_id) VALUES (?, ?, ?)";
        }
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, getCustomerCategoryId(dto.customerCategory));
            stmt.setDouble(2, dto.quota);
            stmt.setString(3, dto.id);
            
            int result = stmt.executeUpdate();
            System.out.println("Updated/Inserted Vietnamese customer record, affected rows: " + result);
            return result > 0;
        }
    }
    
    /**
     * Updates Foreign customer specific data
     */
    private boolean updateForeignCustomer(ElectricityBillDTO dto) throws SQLException {
        if (dto.nationality == null || dto.nationality.trim().isEmpty()) {
            throw new IllegalArgumentException("Foreign customer requires nationality");
        }
        
        // First, delete any existing vietnamese customer record
        deleteVietnameseCustomerRecord(dto.id);
        
        // Check if foreign customer record exists
        String checkSql = "SELECT COUNT(*) FROM foreign_customer WHERE bill_id = ?";
        boolean recordExists = false;
        
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, dto.id);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    recordExists = rs.getInt(1) > 0;
                }
            }
        }
        
        String sql;
        if (recordExists) {
            // Update existing record
            sql = "UPDATE foreign_customer SET nationality = ? WHERE bill_id = ?";
        } else {
            // Insert new record
            sql = "INSERT INTO foreign_customer (nationality, bill_id) VALUES (?, ?)";
        }
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dto.nationality);
            stmt.setString(2, dto.id);
            
            int result = stmt.executeUpdate();
            System.out.println("Updated/Inserted Foreign customer record, affected rows: " + result);
            return result > 0;
        }
    }
    
    /**
     * Delete Vietnamese customer record if exists
     */
    private void deleteVietnameseCustomerRecord(String billId) throws SQLException {
        String sql = "DELETE FROM vietnamese_customer WHERE bill_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, billId);
            int result = stmt.executeUpdate();
            if (result > 0) {
                System.out.println("Deleted Vietnamese customer record for bill: " + billId);
            }
        }
    }
    
    /**
     * Delete Foreign customer record if exists
     */
    private void deleteForeignCustomerRecord(String billId) throws SQLException {
        String sql = "DELETE FROM foreign_customer WHERE bill_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, billId);
            int result = stmt.executeUpdate();
            if (result > 0) {
                System.out.println("Deleted Foreign customer record for bill: " + billId);
            }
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