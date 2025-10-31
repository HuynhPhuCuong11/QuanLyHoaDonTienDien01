package ElectricityBill.presenstation.OpenAddElectricityBillForm;

public class CustomerCategoryItem {
    public String id;
    public String categoryName;
    public String displayName;
    
    public CustomerCategoryItem(String id, String categoryName, String displayName) {
        this.id = id;
        this.categoryName = categoryName;
        this.displayName = displayName;
    }
    
    public CustomerCategoryItem() {
        super();
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}