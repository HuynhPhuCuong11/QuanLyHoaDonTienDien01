package ElectricityBill.presenstation.OpenEditElectricityBill;

import ElectricityBill.business.OpenEditElectricityBill.OpenEditElectricityBillRequestDTO;
import ElectricityBill.presenstation.Publisher;

/**
 * Model for Open Edit Electricity Bill Form
 * Holds the bill data retrieved for editing
 */
public class OpenEditElectricityBillFormModel extends Publisher {
    public boolean isLoading;
    public boolean success;
    public String message;
    public OpenEditElectricityBillRequestDTO billData;
    
    public OpenEditElectricityBillFormModel() {
        this.isLoading = false;
        this.success = false;
        this.message = "";
        this.billData = null;
    }
    
    /**
     * Sets loading state and notifies subscribers
     */
    public void setLoading(boolean loading) {
        this.isLoading = loading;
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
        notifySubscribers();
    }
    
    /**
     * Sets bill data and notifies subscribers
     */
    public void setBillData(OpenEditElectricityBillRequestDTO billData) {
        this.billData = billData;
        notifySubscribers();
    }
    
    /**
     * Resets the model to initial state
     */
    public void reset() {
        this.isLoading = false;
        this.success = false;
        this.message = "";
        this.billData = null;
    }
}