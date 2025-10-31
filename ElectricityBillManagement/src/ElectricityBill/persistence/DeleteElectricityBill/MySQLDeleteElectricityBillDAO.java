package ElectricityBill.persistence.DeleteElectricityBill;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;

public class MySQLDeleteElectricityBillDAO implements DeleteElectricityBillDAOGateway {
    private Connection conn;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public MySQLDeleteElectricityBillDAO() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String username = "root";
        String password = "Cuonghuynh2005#";
        String url = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
        conn = DriverManager.getConnection(url, username, password);
    }

    @Override
    public DeleteElectricityBillDTO delete(String billId) {
        DeleteElectricityBillDTO result = new DeleteElectricityBillDTO();
        result.id = billId;
        
        PreparedStatement selectStmt = null;
        PreparedStatement deleteVietnameseStmt = null;
        PreparedStatement deleteForeignStmt = null;
        PreparedStatement deleteBillStmt = null;
        
        try {
            conn.setAutoCommit(false);
            
            // Fetch bill details before deletion
            String selectSQL = "SELECT b.id, b.customer_name, b.bill_date, ct.type_name AS customer_type, " +
                             "b.quantity, b.unit_price, b.total_amount, " +
                             "CASE " +
                             "    WHEN v.bill_id IS NOT NULL THEN CONCAT(cc.category_name, ' (ĐM: ', v.quota, ')') " +
                             "    WHEN f.bill_id IS NOT NULL THEN f.nationality " +
                             "    ELSE NULL " +
                             "END AS additional_info " +
                             "FROM bill b " +
                             "JOIN customer_type ct ON b.customer_type_id = ct.id " +
                             "LEFT JOIN vietnamese_customer v ON b.id = v.bill_id " +
                             "LEFT JOIN customer_category cc ON v.customer_category_id = cc.id " +
                             "LEFT JOIN foreign_customer f ON b.id = f.bill_id " +
                             "WHERE b.id = ?";
            selectStmt = conn.prepareStatement(selectSQL);
            selectStmt.setString(1, billId);
            ResultSet rs = selectStmt.executeQuery();
            
            if (rs.next()) {
                result.customerName = rs.getString("customer_name");
                result.billDate = rs.getDate("bill_date") != null ? dateFormat.format(rs.getDate("bill_date")) : null;
                result.customerType = rs.getString("customer_type");
                result.quantityKW = String.format("%.2f", rs.getDouble("quantity"));
                result.unitPrice = String.format("%.2f", rs.getDouble("unit_price"));
                result.totalAmount = String.format("%.2f", rs.getDouble("total_amount"));
                result.additionalInfo = rs.getString("additional_info");
            } else {
                conn.rollback();
                result.isDeleted = false;
                result.errorMessage = "Không tìm thấy hóa đơn với ID: " + billId;
                return result;
            }
            rs.close();
            selectStmt.close();
            
            // Delete from vietnamese_customer table
            String deleteVietnameseSQL = "DELETE FROM vietnamese_customer WHERE bill_id = ?";
            deleteVietnameseStmt = conn.prepareStatement(deleteVietnameseSQL);
            deleteVietnameseStmt.setString(1, billId);
            deleteVietnameseStmt.executeUpdate();
            
            // Delete from foreign_customer table
            String deleteForeignSQL = "DELETE FROM foreign_customer WHERE bill_id = ?";
            deleteForeignStmt = conn.prepareStatement(deleteForeignSQL);
            deleteForeignStmt.setString(1, billId);
            deleteForeignStmt.executeUpdate();
            
            // Delete from bill table
            String deleteBillSQL = "DELETE FROM bill WHERE id = ?";
            deleteBillStmt = conn.prepareStatement(deleteBillSQL);
            deleteBillStmt.setString(1, billId);
            int rowsAffected = deleteBillStmt.executeUpdate();
            
            if (rowsAffected > 0) {
                conn.commit();
                result.isDeleted = true;
                result.errorMessage = null;
            } else {
                conn.rollback();
                result.isDeleted = false;
                result.errorMessage = "Không tìm thấy hóa đơn với ID: " + billId;
            }
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            result.isDeleted = false;
            result.errorMessage = "Lỗi khi xóa hóa đơn: " + e.getMessage();
            e.printStackTrace();
        } finally {
            try {
                if (selectStmt != null) selectStmt.close();
                if (deleteVietnameseStmt != null) deleteVietnameseStmt.close();
                if (deleteForeignStmt != null) deleteForeignStmt.close();
                if (deleteBillStmt != null) deleteBillStmt.close();
                conn.setAutoCommit(true);
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return result;
    }
}