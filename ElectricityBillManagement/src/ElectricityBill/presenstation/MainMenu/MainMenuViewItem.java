package ElectricityBill.presenstation.MainMenu;

public class MainMenuViewItem {
    public String optionKey;
    public String displayText;
    public String description;
    public boolean isEnabled;
    public String iconPath;
    
    public MainMenuViewItem(String optionKey, String displayText, String description) {
        this.optionKey = optionKey;
        this.displayText = displayText;
        this.description = description;
        this.isEnabled = true;
        this.iconPath = null;
    }
    
    public MainMenuViewItem(String optionKey, String displayText, String description, boolean isEnabled) {
        this(optionKey, displayText, description);
        this.isEnabled = isEnabled;
    }
}