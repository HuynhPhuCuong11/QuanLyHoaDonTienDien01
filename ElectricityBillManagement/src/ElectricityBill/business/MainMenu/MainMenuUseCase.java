package ElectricityBill.business.MainMenu;

import java.sql.SQLException;
import java.util.List;

import ElectricityBill.business.ElectricityBillListViewUseCase;
import ElectricityBill.business.ElectricityBillViewDTO;
import ElectricityBill.persistence.MySQLElectricityBillListViewDAO;

/**
 * MainUseCase - Use case chính cho việc quản lý danh sách hóa đơn
 * Chịu trách nhiệm khởi tạo và cung cấp dữ liệu cho UI chính
 */
public class MainMenuUseCase {
    private MySQLElectricityBillListViewDAO dao;
    private ElectricityBillListViewUseCase listViewUseCase;
    
    public MainMenuUseCase() throws ClassNotFoundException, SQLException {
        this.dao = new MySQLElectricityBillListViewDAO();
        this.listViewUseCase = new ElectricityBillListViewUseCase(dao);
    }
    
    public MainMenuUseCase(MySQLElectricityBillListViewDAO dao) {
        this.dao = dao;
        this.listViewUseCase = new ElectricityBillListViewUseCase(dao);
    }
    
    /**
     * Khởi tạo dữ liệu cho UI chính
     * @return List<ElectricityBillViewDTO> chứa danh sách hóa đơn
     * @throws SQLException Lỗi cơ sở dữ liệu
     */
    public List<ElectricityBillViewDTO> initializeMainView() throws SQLException {
        return listViewUseCase.execute();
    }
    
    /**
     * Refresh dữ liệu danh sách hóa đơn
     * @return List<ElectricityBillViewDTO> chứa danh sách hóa đơn mới
     * @throws SQLException Lỗi cơ sở dữ liệu
     */
    public List<ElectricityBillViewDTO> refreshBillList() throws SQLException {
        return listViewUseCase.execute();
    }
    
    /**
     * Lấy Use Case cho việc hiển thị danh sách
     * @return ElectricityBillListViewUseCase
     */
    public ElectricityBillListViewUseCase getListViewUseCase() {
        return listViewUseCase;
    }
    
    /**
     * Lấy DAO instance
     * @return MySQLElectricityBillListViewDAO
     */
    public MySQLElectricityBillListViewDAO getDAO() {
        return dao;
    }
    
    /**
     * Kiểm tra kết nối cơ sở dữ liệu
     * @return true nếu kết nối thành công, false nếu thất bại
     */
    public boolean testDatabaseConnection() throws SQLException {
        // Thực hiện một truy vấn đơn giản để kiểm tra kết nối
		listViewUseCase.execute();
		return true;
    }
    
    /**
     * Lấy thống kê cơ bản về số lượng hóa đơn
     * @return MainStatisticsDTO chứa thông tin thống kê
     * @throws SQLException Lỗi cơ sở dữ liệu
     */
    public MainStatisticsDTO getBasicStatistics() throws SQLException {
        List<ElectricityBillViewDTO> listData = listViewUseCase.execute();
        
        MainStatisticsDTO stats = new MainStatisticsDTO();
        stats.totalBills = listData.size();
        stats.vietnameseBills = 0;
        stats.foreignBills = 0;
        
        for (ElectricityBillViewDTO item : listData) {
            if ("Việt Nam".equals(item.customerType)) {
                stats.vietnameseBills++;
            } else {
                stats.foreignBills++;
            }
        }
        
        return stats;
    }
    
    /**
     * DTO cho thống kê cơ bản
     */
    public static class MainStatisticsDTO {
        public int totalBills;
        public int vietnameseBills;
        public int foreignBills;
        
        public MainStatisticsDTO() {}
        
        public MainStatisticsDTO(int totalBills, int vietnameseBills, int foreignBills) {
            this.totalBills = totalBills;
            this.vietnameseBills = vietnameseBills;
            this.foreignBills = foreignBills;
        }
        
        @Override
        public String toString() {
            return String.format("Tổng: %d hóa đơn (VN: %d, NN: %d)", 
                totalBills, vietnameseBills, foreignBills);
        }
    }
}