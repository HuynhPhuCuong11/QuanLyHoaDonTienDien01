package ElectricityBill.business.MainMenu;

import java.util.List;

/**
 * DTO for Main Menu view data
 */
public class MainMenuViewDTO {
    public String title;
    public List<String> menuOptions;
    public String statusMessage;
    public boolean isLoading;
    public int totalBillCount;
    
    public MainMenuViewDTO() {
        this.isLoading = false;
        this.totalBillCount = 0;
        this.title = "Quản lý Hóa đơn Tiền điện";
        this.statusMessage = "Sẵn sàng";
    }
    
    public MainMenuViewDTO(String title, List<String> menuOptions, String statusMessage) {
        this();
        this.title = title;
        this.menuOptions = menuOptions;
        this.statusMessage = statusMessage;
    }
}