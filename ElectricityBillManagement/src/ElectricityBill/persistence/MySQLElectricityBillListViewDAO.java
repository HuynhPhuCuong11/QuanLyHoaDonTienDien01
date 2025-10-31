package ElectricityBill.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class MySQLElectricityBillListViewDAO implements ElectricityBillListViewDAOGateway {
    private Connection conn;

    public MySQLElectricityBillListViewDAO() throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        String username = "root";
        String password = "Cuonghuynh2005#";
        String url = "jdbc:mysql://localhost:3306/electricity_bills?useSSL=false&serverTimezone=UTC";
        conn = DriverManager.getConnection(url, username, password);
        System.out.println("Connected to MySQL database!");
    }
    
    public List<ElectricityBillDTO> getAll() {
        List<ElectricityBillDTO> list = new ArrayList<ElectricityBillDTO>();
        Statement stmt = null;
        ResultSet rs = null;
        
        String sql = "SELECT b.*, ct.type_name as customer_type, " +
                    "cc.category_name as customer_category, vc.quota, fc.nationality " +
                    "FROM bill b " +
                    "INNER JOIN customer_type ct ON b.customer_type_id = ct.id " +
                    "LEFT JOIN vietnamese_customer vc ON b.id = vc.bill_id " +
                    "LEFT JOIN customer_category cc ON vc.customer_category_id = cc.id " +
                    "LEFT JOIN foreign_customer fc ON b.id = fc.bill_id " +
                    "ORDER BY b.bill_date DESC";
        
        try {
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        try {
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
        }
        
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return list;
    }
    
    public static void main(String[] args) {
        try {
            MySQLElectricityBillListViewDAO dao = new MySQLElectricityBillListViewDAO();
            List<ElectricityBillDTO> bills = dao.getAll();
            System.out.println("Found " + bills.size() + " bills");
            for (ElectricityBillDTO bill : bills) {
                System.out.println("Bill ID: " + bill.id + ", Customer: " + bill.customerName);
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}