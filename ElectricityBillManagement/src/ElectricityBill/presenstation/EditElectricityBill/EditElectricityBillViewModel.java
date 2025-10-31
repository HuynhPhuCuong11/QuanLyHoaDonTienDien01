package ElectricityBill.presenstation.EditElectricityBill;

import ElectricityBill.presenstation.Publisher;

/**
 * ViewModel for Edit Electricity Bill feature
 * Holds the presentation state and notifies subscribers of changes
 */
public class EditElectricityBillViewModel extends Publisher {
    public boolean isLoading;
    public boolean success;
    public String message;
    public String billId;
    public double totalAmount;
    public EditElectricityBillItem resultItem;
    
    public EditElectricityBillViewModel() {
        this.isLoading = false;
        this.success = false;
        this.message = "";
        this.billId = "";
        this.totalAmount = 0.0;
        this.resultItem = new EditElectricityBillItem();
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
        this.resultItem = new EditElectricityBillItem();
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
            this.resultItem = new EditElectricityBillItem();
        }
        this.resultItem.statusMessage = errorMessage;
        notifySubscribers();
    }
    
    /**
     * Updates the result item and notifies subscribers
     */
    public void setResultItem(EditElectricityBillItem resultItem) {
        this.resultItem = resultItem != null ? resultItem : new EditElectricityBillItem();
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