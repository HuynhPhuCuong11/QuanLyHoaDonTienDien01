package ElectricityBill.persistence.SearchBills;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySQLSearchElectricityBillDAO implements SearchElectricityBillDAOGateway {
    private Connection conn;

    public MySQLSearchElectricityBillDAO() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String username = "root";
        String password = "Cuonghuynh2005#";
        String url = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
        conn = DriverManager.getConnection(url, username, password);
        System.out.println("Connected to MySQL database!");
    }
    
    @Override
    public List<SearchElectricityBillDTO> searchBills(String keyword) {
        List<SearchElectricityBillDTO> list = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT b.*, ct.type_name as customer_type, " +
                    "cc.category_name as customer_category, vc.quota, fc.nationality " +
                    "FROM bill b " +
                    "INNER JOIN customer_type ct ON b.customer_type_id = ct.id " +
                    "LEFT JOIN vietnamese_customer vc ON b.id = vc.bill_id " +
                    "LEFT JOIN customer_category cc ON vc.customer_category_id = cc.id " +
                    "LEFT JOIN foreign_customer fc ON b.id = fc.bill_id " +
                    "WHERE b.id LIKE ? OR b.customer_name LIKE ? OR fc.nationality LIKE ? " +
                    "ORDER BY b.bill_date DESC";
        
        try {
            pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                SearchElectricityBillDTO dto = new SearchElectricityBillDTO();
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
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return list;
    }
    
    public static void main(String[] args) {
        try {
            MySQLSearchElectricityBillDAO dao = new MySQLSearchElectricityBillDAO();
            List<SearchElectricityBillDTO> bills = dao.searchBills("Nguyen");
            System.out.println("Found " + bills.size() + " bills matching 'Nguyen'");
            for (SearchElectricityBillDTO bill : bills) {
                System.out.println("Bill ID: " + bill.id + ", Customer: " + bill.customerName);
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }
}