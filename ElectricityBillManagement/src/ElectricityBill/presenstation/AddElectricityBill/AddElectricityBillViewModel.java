package ElectricityBill.presenstation.AddElectricityBill;

import ElectricityBill.presenstation.Publisher;

/**
 * ViewModel for Add Electricity Bill feature
 * Holds the presentation state and notifies subscribers of changes
 */
public class AddElectricityBillViewModel extends Publisher {
    public boolean isLoading;
    public boolean success;
    public String message;
    public String billId;
    public double totalAmount;
    public AddElectricityBillItem resultItem;
    
    public AddElectricityBillViewModel() {
        this.isLoading = false;
        this.success = false;
        this.message = "";
        this.billId = "";
        this.totalAmount = 0.0;
        this.resultItem = new AddElectricityBillItem();
    }
    
    /**
     * Resets the view model to initial state
     */
    public void reset() {
        this.isLoading = false;
        this.success = false;
        this.message = "";
        this.billId = "";
        this.totalAmount = 0.0;
        this.resultItem = new AddElectricityBillItem();
        // Don't notify subscribers here as this might be called during cleanup
    }
    
    /**
     * Sets loading state and notifies subscribers
     */
    public void setLoading(boolean loading) {
        this.isLoading = loading;
        if (loading) {
            this.resultItem.statusMessage = "Đang xử lý...";
        }
        notifySubscribers();
    }
    
    /**
     * Sets success state with message and notifies subscribers
     */
    public void setSuccess(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.isLoading = false;
        notifySubscribers();
    }
    
    /**
     * Sets error state with message and notifies subscribers
     */
    public void setError(String errorMessage) {
        this.success = false;
        this.message = errorMessage;
        this.isLoading = false;
        if (this.resultItem == null) {
            this.resultItem = new AddElectricityBillItem();
        }
        this.resultItem.statusMessage = errorMessage;
        notifySubscribers();
    }
    
    /**
     * Updates the result item and notifies subscribers
     */
    public void setResultItem(AddElectricityBillItem resultItem) {
        this.resultItem = resultItem != null ? resultItem : new AddElectricityBillItem();
        notifySubscribers();
    }
    
    /**
     * Safely notify subscribers with error handling
     */
    @Override
    public void notifySubscribers() {
        try {
            super.notifySubscribers();
        } catch (Exception e) {
            System.err.println("Error notifying subscribers: " + e.getMessage());
            e.printStackTrace();
        }
    }
}