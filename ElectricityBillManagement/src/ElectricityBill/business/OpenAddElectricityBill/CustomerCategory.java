package ElectricityBill.business.OpenAddElectricityBill;

public class CustomerCategory {
    private int id;
    private String categoryName;
    private String displayName;
    
    public CustomerCategory(int id, String categoryName, String displayName) {
        this.id = id;
        this.categoryName = categoryName;
        this.displayName = displayName;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}