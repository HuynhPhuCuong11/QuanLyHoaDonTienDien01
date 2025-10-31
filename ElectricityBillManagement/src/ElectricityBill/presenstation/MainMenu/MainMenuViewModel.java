package ElectricityBill.presenstation.MainMenu;

import java.util.List;
import ElectricityBill.presenstation.Publisher;

public class MainMenuViewModel extends Publisher {
    public String title;
    public List<MainMenuViewItem> menuItems;
    public String statusMessage;
    public boolean isLoading;
    
    public void setTitle(String title) {
        this.title = title;
        notifySubscribers();
    }
    
    public void setMenuItems(List<MainMenuViewItem> menuItems) {
        this.menuItems = menuItems;
        notifySubscribers();
    }
    
    public void setStatusMessage(String message) {
        this.statusMessage = message;
        notifySubscribers();
    }
    
    public void setLoading(boolean isLoading) {
        this.isLoading = isLoading;
        notifySubscribers();
    }
}