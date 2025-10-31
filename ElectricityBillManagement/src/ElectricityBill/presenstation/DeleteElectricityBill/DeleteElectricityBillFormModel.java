package ElectricityBill.presenstation.DeleteElectricityBill;

import ElectricityBill.presenstation.Publisher;

public class DeleteElectricityBillFormModel extends Publisher {
    // Delete operation results
    public boolean isDeleted = false;
    public String resultMessage;
    public String errorMessage;
    public DeleteElectricityBillViewItem resultItem; // Stores bill details
    
    public DeleteElectricityBillFormModel() {
        clearState();
    }
    
    // Clear all state
    public void clearState() {
        this.isDeleted = false;
        this.resultMessage = null;
        this.errorMessage = null;
        this.resultItem = null;
        notifySubscribers();
    }
    
    // Set delete operation result
    public void setDeleteResult(boolean isDeleted, String message, DeleteElectricityBillViewItem item) {
        System.out.println("DeleteElectricityBillFormModel: Setting delete result...");
        System.out.println("  - isDeleted: " + isDeleted);
        System.out.println("  - message: " + message);
        System.out.println("  - item: " + (item != null ? "NOT NULL" : "NULL"));
        
        this.isDeleted = isDeleted;
        this.resultItem = item; // LUÔN SET resultItem nếu có
        
        if (isDeleted) {
            this.resultMessage = message;
            this.errorMessage = null;
        } else {
            this.errorMessage = message;
            this.resultMessage = null;
        }
        
        System.out.println("DeleteElectricityBillFormModel: Notifying subscribers...");
        notifySubscribers();
        System.out.println("DeleteElectricityBillFormModel: Subscribers notified");
    }
    
    // Check if operation was successful
    public boolean isSuccessful() {
        return isDeleted && resultMessage != null;
    }
}