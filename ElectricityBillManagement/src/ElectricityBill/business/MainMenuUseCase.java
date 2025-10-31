package ElectricityBill.business;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import ElectricityBill.persistence.MySQLElectricityBillListViewDAO;
import ElectricityBill.presenstation.BillListViewUI;
import ElectricityBill.presenstation.ElectricityBillListViewController;
import ElectricityBill.presenstation.ElectricityBillViewModel;

public class MainMenuUseCase {
    public void handleMenuSelection(String option) {
    	if ("view_customers".equals(option)) {
            try {
                MySQLElectricityBillListViewDAO dao = new MySQLElectricityBillListViewDAO();
                ElectricityBillListViewUseCase useCase = new ElectricityBillListViewUseCase(dao);
                ElectricityBillViewModel viewModel = new ElectricityBillViewModel();
                ElectricityBillListViewController controller = new ElectricityBillListViewController(viewModel, useCase);
                BillListViewUI billListView = new BillListViewUI();
                viewModel.registerSubscriber(billListView); // Đăng ký Observer
                controller.execute(); // Tải dữ liệu trước
                billListView.setViewModel(viewModel); // Gắn ViewModel
                billListView.setController(controller); // Gắn Controller (sau khi thêm phương thức)
                SwingUtilities.invokeLater(() -> billListView.setVisible(true));
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}