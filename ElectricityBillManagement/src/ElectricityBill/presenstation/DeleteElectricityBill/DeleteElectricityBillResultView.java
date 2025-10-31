package ElectricityBill.presenstation.DeleteElectricityBill;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import ElectricityBill.presenstation.Subscriber;

/**
 * View for displaying the result of deleting an electricity bill
 */
public class DeleteElectricityBillResultView extends JDialog implements Subscriber {
    
    // Status display
    private JLabel lblStatus;
    private JLabel lblMessage;
    
    // Button
    private JButton btnClose;
    
    // Model
    private DeleteElectricityBillFormModel model;
    
    public DeleteElectricityBillResultView() {
        super((JDialog) null, "Kết quả xóa hóa đơn", true); // Modal dialog
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    /**
     * Sets the view model and subscribes to it
     */
    public void setModel(DeleteElectricityBillFormModel model) {
        this.model = model;
        if (model != null) {
            // Subscribe to model updates
            model.registerSubscriber(this);
        }
        // Update view immediately with current model state
        updateView();
    }
    
    private void initializeComponents() {
        // Initialize status components
        lblStatus = new JLabel("Đang xử lý...", SwingConstants.CENTER);
        lblStatus.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        
        lblMessage = new JLabel(" ", SwingConstants.CENTER);
        lblMessage.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        
        // Initialize button
        btnClose = new JButton("Đóng");
    }
    
    private void setupLayout() {
        setTitle("Kết quả xóa hóa đơn");
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(400, 200);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusPanel.add(lblStatus, BorderLayout.NORTH);
        statusPanel.add(lblMessage, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnClose);
        
        // Add panels to main panel
        mainPanel.add(statusPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void setupEventHandlers() {
        // Close button action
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
            System.out.println("DeleteResultView: Model is null!");
            return;
        }
        
        System.out.println("DeleteResultView: Updating view...");
        System.out.println("  - isDeleted: " + model.isDeleted);
        System.out.println("  - resultMessage: " + model.resultMessage);
        System.out.println("  - errorMessage: " + model.errorMessage);
        
        // Update status and message
        if (model.isDeleted) {
            lblStatus.setText("✓ XÓA THÀNH CÔNG");
            lblStatus.setForeground(java.awt.Color.GREEN);
            lblMessage.setText(model.resultMessage != null ? model.resultMessage : "Đã xóa hóa đơn thành công");
        } else {
            lblStatus.setText("✗ XÓA THẤT BẠI");
            lblStatus.setForeground(java.awt.Color.RED);
            lblMessage.setText(model.errorMessage != null ? model.errorMessage : "Không thể xóa hóa đơn");
        }
        
        System.out.println("DeleteResultView: Update completed");
        repaint();
    }
    
    /**
     * Closes the view
     */
    @Override
    public void dispose() {
        // Unregister from model if needed
        if (model != null) {
            model = null;
        }
        super.dispose();
    }
}