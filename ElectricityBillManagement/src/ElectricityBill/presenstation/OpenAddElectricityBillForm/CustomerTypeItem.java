package ElectricityBill.presenstation.OpenAddElectricityBillForm;

public class CustomerTypeItem {
    public String id;
    public String typeName;
    public String displayName;
    
    public CustomerTypeItem(String id, String typeName, String displayName) {
        this.id = id;
        this.typeName = typeName;
        this.displayName = displayName;
    }
    
    public CustomerTypeItem() {
        super();
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}