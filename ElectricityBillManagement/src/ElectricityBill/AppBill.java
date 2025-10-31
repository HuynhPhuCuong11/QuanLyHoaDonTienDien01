package ElectricityBill;

import javax.swing.SwingUtilities;

import ElectricityBill.presenstation.MainMenu.MainMenuUI;

/**
 * AppBill - Main application entry point
 * Khởi động ứng dụng với MainMenuUI thay vì BillListViewUI
 */
public class AppBill {
    public static void main(String[] args) {
        // Sử dụng SwingUtilities.invokeLater để đảm bảo UI được tạo trên Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Set Look and Feel cho ứng dụng
                javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Nếu không set được Look and Feel, sử dụng mặc định
                System.err.println("Không thể thiết lập Look and Feel: " + e.getMessage());
            }
            
            // Tạo và hiển thị MainMenuUI
            try {
                MainMenuUI mainUI = new MainMenuUI();
                mainUI.setVisible(true);
                
                System.out.println("Ứng dụng Quản lý Hóa đơn Tiền điện đã khởi động thành công!");
                
            } catch (Exception e) {
                System.err.println("Lỗi khi khởi động ứng dụng: " + e.getMessage());
                e.printStackTrace();
                
                // Hiển thị dialog lỗi nếu có thể
                javax.swing.JOptionPane.showMessageDialog(null, 
                    "Lỗi khi khởi động ứng dụng:\n" + e.getMessage(), 
                    "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
                
                // Thoát ứng dụng với mã lỗi
                System.exit(1);
            }
        });
    }
}