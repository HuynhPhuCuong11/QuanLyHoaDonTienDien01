package ElectricityBill.presenstation.AddElectricityBill;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import ElectricityBill.presenstation.Subscriber;

/**
 * View for displaying the result of adding an electricity bill
 */
public class AddElectricityBillResultView extends JDialog implements Subscriber {
    
    // Display fields
    private JTextField txtBillId;
    private JTextField txtCustomerName;
    private JTextField txtBillDate;
    private JTextField txtCustomerType;
    private JTextField txtQuantityKW;
    private JTextField txtUnitPrice;
    private JTextField txtTotalAmount;
    private JTextField txtCustomerCategory;
    private JTextField txtQuota;
    private JTextField txtNationality;
    private JLabel lblStatus;
    private JProgressBar progressBar;
    
    // Button
    private JButton btnClose;
    
    // Model
    private AddElectricityBillViewModel model;
    
    // Action listener
    private ActionListener closeActionListener;
    
    public AddElectricityBillResultView() {
        super((JDialog) null, "Kết quả thêm hóa đơn điện", true); // Modal dialog
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    /**
     * Sets the view model and subscribes to it
     */
    public void setModel(AddElectricityBillViewModel model) {
        this.model = model;
        updateView();
    }
    
    /**
     * Sets action listener for close button
     */
    public void setCloseActionListener(ActionListener closeListener) {
        this.closeActionListener = closeListener;
        
        // Remove existing listeners safely
        if (closeListener != null) {
            ActionListener[] listeners = btnClose.getActionListeners();
            for (ActionListener listener : listeners) {
                btnClose.removeActionListener(listener);
            }
            btnClose.addActionListener(closeListener);
        }
    }
    
    private void initializeComponents() {
        // Initialize text fields (all read-only)
        txtBillId = new JTextField(20);
        txtBillId.setEditable(false);
        
        txtCustomerName = new JTextField(20);
        txtCustomerName.setEditable(false);
        
        txtBillDate = new JTextField(20);
        txtBillDate.setEditable(false);
        
        txtCustomerType = new JTextField(20);
        txtCustomerType.setEditable(false);
        
        txtQuantityKW = new JTextField(20);
        txtQuantityKW.setEditable(false);
        
        txtUnitPrice = new JTextField(20);
        txtUnitPrice.setEditable(false);
        
        txtTotalAmount = new JTextField(20);
        txtTotalAmount.setEditable(false);
        
        txtCustomerCategory = new JTextField(20);
        txtCustomerCategory.setEditable(false);
        
        txtQuota = new JTextField(20);
        txtQuota.setEditable(false);
        
        txtNationality = new JTextField(20);
        txtNationality.setEditable(false);
        
        // Initialize status components
        lblStatus = new JLabel("Sẵn sàng");
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        
        // Initialize button
        btnClose = new JButton("Đóng");
    }
    
    private void setupLayout() {
        setTitle("Kết quả thêm hóa đơn điện");
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Result panel
        JPanel resultPanel = createResultPanel();
        
        // Status panel
        JPanel statusPanel = createStatusPanel();
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        
        // Add panels to main panel
        mainPanel.add(statusPanel, BorderLayout.NORTH);
        mainPanel.add(resultPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createResultPanel() {
        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new GridBagLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Thông tin hóa đơn đã thêm"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Basic information
        gbc.gridx = 0; gbc.gridy = 0;
        resultPanel.add(new JLabel("Mã hóa đơn:"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtBillId, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        resultPanel.add(new JLabel("Tên khách hàng:"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtCustomerName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        resultPanel.add(new JLabel("Ngày hóa đơn:"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtBillDate, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        resultPanel.add(new JLabel("Loại khách hàng:"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtCustomerType, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        resultPanel.add(new JLabel("Số lượng (kW):"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtQuantityKW, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        resultPanel.add(new JLabel("Đơn giá:"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtUnitPrice, gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        resultPanel.add(new JLabel("Thành tiền:"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtTotalAmount, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        resultPanel.add(new JLabel("Loại KH (VN):"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtCustomerCategory, gbc);
        
        gbc.gridx = 0; gbc.gridy = 8;
        resultPanel.add(new JLabel("Định mức (VN):"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtQuota, gbc);
        
        gbc.gridx = 0; gbc.gridy = 9;
        resultPanel.add(new JLabel("Quốc tịch (NN):"), gbc);
        gbc.gridx = 1;
        resultPanel.add(txtNationality, gbc);
        
        return resultPanel;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(new JLabel("Trạng thái:"));
        statusPanel.add(lblStatus);
        statusPanel.add(progressBar);
        return statusPanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnClose);
        return buttonPanel;
    }
    
    private void setupEventHandlers() {
        // Default close action
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> updateView());
    }
    
    private void updateView() {
        if (model == null) {
            System.out.println("ResultView: Model is null");
            return;
        }
        
        System.out.println("ResultView: Updating view: isLoading=" + model.isLoading + ", success=" + model.success + ", resultItem=" + model.resultItem);
        // Update loading state
        progressBar.setVisible(model.isLoading);
        
        // Update status
        if (model.isLoading) {
            lblStatus.setText("Đang xử lý...");
        } else if (model.success) {
            lblStatus.setText("Thành công");
        } else {
            lblStatus.setText("Lỗi: " + (model.message != null ? model.message : "Không xác định"));
        }
        
        // Update fields from result item
        AddElectricityBillItem item = model.resultItem;
        if (item != null) {
            System.out.println("ResultView: Populating fields with item: " + item);
            txtBillId.setText(item.billId != null ? item.billId : "");
            txtCustomerName.setText(item.customerName != null ? item.customerName : "");
            txtBillDate.setText(item.billDate != null ? item.billDate : "");
            txtCustomerType.setText(item.customerType != null ? item.customerType : "");
            txtQuantityKW.setText(item.quantityKW != null ? item.quantityKW : "");
            txtUnitPrice.setText(item.unitPrice != null ? item.unitPrice : "");
            txtTotalAmount.setText(item.totalAmount != null ? item.totalAmount : "");
            txtCustomerCategory.setText(item.customerCategory != null ? item.customerCategory : "");
            txtQuota.setText(item.quota != null ? item.quota : "");
            txtNationality.setText(item.nationality != null ? item.nationality : "");
        } else {
            System.out.println("ResultView: Result item is null, clearing fields");
            clearAllFields();
        }
        
        // Enable/disable button based on state
        btnClose.setEnabled(!model.isLoading);
        
        repaint();
    }
    
    /**
     * Clears all text fields
     */
    private void clearAllFields() {
        txtBillId.setText("");
        txtCustomerName.setText("");
        txtBillDate.setText("");
        txtCustomerType.setText("");
        txtQuantityKW.setText("");
        txtUnitPrice.setText("");
        txtTotalAmount.setText("");
        txtCustomerCategory.setText("");
        txtQuota.setText("");
        txtNationality.setText("");
    }
    
    /**
     * Closes the view
     */
    @Override
    public void dispose() {
        // Unregister from model if needed
        if (model != null) {
            // Note: Add unregisterSubscriber call if Publisher class has this method
            // model.unregisterSubscriber(this);
            model = null;
        }
        super.dispose();
    }
}