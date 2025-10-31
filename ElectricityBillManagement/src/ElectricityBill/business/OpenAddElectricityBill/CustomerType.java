package ElectricityBill.business.OpenAddElectricityBill;

public class CustomerType {
    private int id;
    private String typeName;
    private String displayName;
    
    public CustomerType(int id, String typeName, String displayName) {
        this.id = id;
        this.typeName = typeName;
        this.displayName = displayName;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTypeName() {
        return typeName;
    }
    
    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}