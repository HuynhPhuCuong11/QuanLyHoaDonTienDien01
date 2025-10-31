package ElectricityBill.persistence.MonthFilter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ElectricityBill.persistence.ElectricityBillDTO;

public class MySQLElectricityBillMonthFilterDAO implements ElectricityBillMonthFilterDAOGateway {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Cuonghuynh2005#";
    private static final String URL = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";

    public MySQLElectricityBillMonthFilterDAO() throws ClassNotFoundException, SQLException {
        Class.forName(DRIVER);
        System.out.println("MySQL Driver loaded for month filter!");
    }
    
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
    
    @Override
    public List<ElectricityBillDTO> getBillsByMonth(int month, int year) {
        List<ElectricityBillDTO> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT b.*, ct.type_name as customer_type, " +
                    "cc.category_name as customer_category, vc.quota, fc.nationality " +
                    "FROM bill b " +
                    "INNER JOIN customer_type ct ON b.customer_type_id = ct.id " +
                    "LEFT JOIN vietnamese_customer vc ON b.id = vc.bill_id " +
                    "LEFT JOIN customer_category cc ON vc.customer_category_id = cc.id " +
                    "LEFT JOIN foreign_customer fc ON b.id = fc.bill_id " +
                    "WHERE MONTH(b.bill_date) = ? AND YEAR(b.bill_date) = ? " +
                    "ORDER BY b.bill_date DESC";
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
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
                
                list.add(dto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi lấy dữ liệu hóa đơn theo tháng: " + e.getMessage(), e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        
        return list;
    }
    
    @Override
    public int getTotalBillsInMonth(int month, int year) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int count = 0;
        
        String sql = "SELECT COUNT(*) as total FROM bill b " +
                    "WHERE MONTH(b.bill_date) = ? AND YEAR(b.bill_date) = ?";
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi đếm số lượng hóa đơn: " + e.getMessage(), e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        
        return count;
    }
    
    @Override
    public double getTotalAmountInMonth(int month, int year) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        double totalAmount = 0.0;
        
        String sql = "SELECT SUM(b.total_amount) as total_amount FROM bill b " +
                    "WHERE MONTH(b.bill_date) = ? AND YEAR(b.bill_date) = ?";
        
        try {
            conn = getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, month);
            pstmt.setInt(2, year);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                totalAmount = rs.getDouble("total_amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khi tính tổng tiền: " + e.getMessage(), e);
        } finally {
            closeResources(rs, pstmt, conn);
        }
        
        return totalAmount;
    }
    
    private void closeResources(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Test method
    public static void main(String[] args) {
        try {
            MySQLElectricityBillMonthFilterDAO dao = new MySQLElectricityBillMonthFilterDAO();
            
            // Test getting bills by month
            List<ElectricityBillDTO> bills = dao.getBillsByMonth(12, 2024);
            System.out.println("Found " + bills.size() + " bills for December 2024");
            for (ElectricityBillDTO bill : bills) {
                System.out.println("Bill ID: " + bill.id + ", Customer: " + bill.customerName + 
                                 ", Date: " + bill.billDate);
            }
            
            // Test statistics
            int totalBills = dao.getTotalBillsInMonth(12, 2024);
            double totalAmount = dao.getTotalAmountInMonth(12, 2024);
            System.out.println("Total bills: " + totalBills);
            System.out.println("Total amount: " + totalAmount);
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("SQL Exception: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("General Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}