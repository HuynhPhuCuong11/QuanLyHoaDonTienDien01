package ElectricityBill.presenstation.MainMenu;

import java.sql.SQLException;
import ElectricityBill.business.ElectricityBillListViewUseCase;
import ElectricityBill.business.MainMenu.MainMenuUseCase;  // Fixed import
import ElectricityBill.presenstation.ElectricityBillListViewController;
import ElectricityBill.presenstation.ElectricityBillViewModel;

/**
 * MainController - Controller cho UI chính
 * Quản lý tương tác giữa MainUI và business logic
 */
public class MainMenuController {
    private MainMenuUseCase mainUseCase;  // Fixed class name
    private ElectricityBillViewModel viewModel;
    private ElectricityBillListViewController listViewController;
    
    public MainMenuController(ElectricityBillViewModel viewModel) throws ClassNotFoundException, SQLException {
        this.viewModel = viewModel;
        this.mainUseCase = new MainMenuUseCase();  // Fixed class name
        this.listViewController = new ElectricityBillListViewController(
            viewModel, mainUseCase.getListViewUseCase());
    }
    
    public MainMenuController(ElectricityBillViewModel viewModel, MainMenuUseCase mainUseCase) {  // Fixed parameter type
        this.viewModel = viewModel;
        this.mainUseCase = mainUseCase;
        this.listViewController = new ElectricityBillListViewController(
            viewModel, mainUseCase.getListViewUseCase());
    }
    
    /**
     * Khởi tạo dữ liệu cho ứng dụng
     * @throws SQLException Lỗi cơ sở dữ liệu
     */
    public void initializeApplication() throws SQLException {
        listViewController.execute();
    }
    
    /**
     * Refresh danh sách hóa đơn
     * @throws SQLException Lỗi cơ sở dữ liệu
     */
    public void refreshBillList() throws SQLException {
        listViewController.execute();
    }
    
    /**
     * Lấy thống kê cơ bản
     * @return MainStatisticsDTO chứa thông tin thống kê
     * @throws SQLException Lỗi cơ sở dữ liệu
     */
    public MainMenuUseCase.MainStatisticsDTO getStatistics() throws SQLException {
        return mainUseCase.getBasicStatistics();
    }
    
    /**
     * Kiểm tra kết nối cơ sở dữ liệu
     * @return true nếu kết nối thành công
     * @throws SQLException 
     */
    public boolean testConnection() throws SQLException {
        return mainUseCase.testDatabaseConnection();
    }
    
    /**
     * Lấy ViewModel hiện tại
     * @return ElectricityBillViewModel
     */
    public ElectricityBillViewModel getViewModel() {
        return viewModel;
    }
    
    /**
     * Lấy MainMenuUseCase
     * @return MainMenuUseCase
     */
    public MainMenuUseCase getMainUseCase() {  // Fixed return type
        return mainUseCase;
    }
    
    /**
     * Lấy ElectricityBillListViewController để sử dụng cho các chức năng khác
     * @return ElectricityBillListViewController
     */
    public ElectricityBillListViewController getListViewController() {
        return listViewController;
    }
}