package ElectricityBill.presenstation.MonthFilter;

public class ElectricityBillMonthFilterViewItem {
    public int stt;
    public String id;
    public String customerName;
    public String billDate;
    public String customerType;
    public String quantityKW;
    public String unitPrice;
    public String totalAmount;
    public String additionalInfo;
    
    // Month filter specific fields
    public int month;
    public int year;
    public String monthYearDisplay;
    
    public ElectricityBillMonthFilterViewItem() {
        // Default constructor
    }
    
    public ElectricityBillMonthFilterViewItem(int stt, String id, String customerName, 
                                            String billDate, String customerType, 
                                            String quantityKW, String unitPrice, 
                                            String totalAmount, String additionalInfo,
                                            int month, int year) {
        this.stt = stt;
        this.id = id;
        this.customerName = customerName;
        this.billDate = billDate;
        this.customerType = customerType;
        this.quantityKW = quantityKW;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.additionalInfo = additionalInfo;
        this.month = month;
        this.year = year;
        this.monthYearDisplay = month + "/" + year;
    }
    
    /**
     * Copy từ ElectricityBillViewItem
     */
    public static ElectricityBillMonthFilterViewItem fromElectricityBillViewItem(
            ElectricityBill.presenstation.ElectricityBillViewItem item, int month, int year) {
        ElectricityBillMonthFilterViewItem monthItem = new ElectricityBillMonthFilterViewItem();
        monthItem.stt = item.stt;
        monthItem.id = item.id;
        monthItem.customerName = item.customerName;
        monthItem.billDate = item.billDate;
        monthItem.customerType = item.customerType;
        monthItem.quantityKW = item.quantityKW;
        monthItem.unitPrice = item.unitPrice;
        monthItem.totalAmount = item.totalAmount;
        monthItem.additionalInfo = item.additionalInfo;
        monthItem.month = month;
        monthItem.year = year;
        monthItem.monthYearDisplay = month + "/" + year;
        return monthItem;
    }
    
    /**
     * Chuyển đổi về ElectricityBillViewItem
     */
    public ElectricityBill.presenstation.ElectricityBillViewItem toElectricityBillViewItem() {
        ElectricityBill.presenstation.ElectricityBillViewItem item = 
            new ElectricityBill.presenstation.ElectricityBillViewItem();
        item.stt = this.stt;
        item.id = this.id;
        item.customerName = this.customerName;
        item.billDate = this.billDate;
        item.customerType = this.customerType;
        item.quantityKW = this.quantityKW;
        item.unitPrice = this.unitPrice;
        item.totalAmount = this.totalAmount;
        item.additionalInfo = this.additionalInfo;
        return item;
    }
    
    @Override
    public String toString() {
        return "ElectricityBillMonthFilterViewItem{" +
                "stt=" + stt +
                ", id='" + id + '\'' +
                ", customerName='" + customerName + '\'' +
                ", billDate='" + billDate + '\'' +
                ", customerType='" + customerType + '\'' +
                ", monthYearDisplay='" + monthYearDisplay + '\'' +
                '}';
    }
}