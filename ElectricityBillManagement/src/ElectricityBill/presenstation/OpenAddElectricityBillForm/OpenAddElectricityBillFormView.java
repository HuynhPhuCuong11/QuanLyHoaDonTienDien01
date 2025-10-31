package ElectricityBill.presenstation.OpenAddElectricityBillForm;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import ElectricityBill.business.AddElectricityBill.AddElectricityBillUseCase;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillRequestDTO;
import ElectricityBill.persistence.AddElectricityBill.MySQLAddElectricityBillDAO;
import ElectricityBill.presenstation.Subscriber;
import ElectricityBill.presenstation.AddElectricityBill.AddElectricityBillController;
import ElectricityBill.presenstation.AddElectricityBill.AddElectricityBillResultView;
import ElectricityBill.presenstation.AddElectricityBill.AddElectricityBillViewModel;

/**
 * View for the Add Electricity Bill form
 * Handles user input and displays the form for adding new electricity bills
 */
public class OpenAddElectricityBillFormView extends JFrame implements Subscriber {
    
    // Form input fields
    private JTextField txtId;
    private JTextField txtCustomerName;
    private JTextField txtBillDate;
    private JComboBox<CustomerTypeItem> cmbCustomerType;
    private JComboBox<CustomerCategoryItem> cmbCustomerCategory;
    private JTextField txtQuantity;
    private JTextField txtUnitPrice;
    
    // Vietnamese customer specific fields
    private JPanel pnlVietnameseFields;
    private JTextField txtQuota;
    
    // Foreign customer specific fields
    private JPanel pnlForeignFields;
    private JTextField txtNationality;
    
    // Action buttons
    private JButton btnSave;
    private JButton btnCancel;
    private JButton btnClear;
    
    // Model reference
    private OpenAddElectricityBillFormModel model;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    public OpenAddElectricityBillFormView() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        txtId = new JTextField(20);
        txtCustomerName = new JTextField(20);
        txtBillDate = new JTextField(20);
        cmbCustomerType = new JComboBox<CustomerTypeItem>();
        cmbCustomerCategory = new JComboBox<CustomerCategoryItem>();
        txtQuantity = new JTextField(20);
        txtUnitPrice = new JTextField(20);
        txtQuota = new JTextField(20);
        txtNationality = new JTextField(20);
        
        btnSave = new JButton("Lưu");
        btnCancel = new JButton("Hủy");
        btnClear = new JButton("Xóa trắng");
        
        pnlVietnameseFields = new JPanel();
        pnlForeignFields = new JPanel();
        
        // Set custom renderer for comboboxes
        cmbCustomerType.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CustomerTypeItem) {
                    CustomerTypeItem type = (CustomerTypeItem) value;
                    setText(type.displayName);
                }
                return this;
            }
        });
        
        cmbCustomerCategory.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof CustomerCategoryItem) {
                    CustomerCategoryItem category = (CustomerCategoryItem) value;
                    setText(category.displayName);
                }
                return this;
            }
        });
        
        // Set default date
        txtBillDate.setText(dateFormat.format(new Date()));
        
        // Set tooltips
        txtId.setToolTipText("Nhập mã hóa đơn (tối đa 20 ký tự)");
        txtCustomerName.setToolTipText("Nhập tên khách hàng (tối đa 100 ký tự)");
        txtBillDate.setToolTipText("Nhập ngày theo định dạng dd/MM/yyyy");
        txtQuantity.setToolTipText("Nhập số lượng điện tiêu thụ (kW)");
        txtUnitPrice.setToolTipText("Nhập đơn giá");
        txtQuota.setToolTipText("Nhập định mức cho khách hàng Việt Nam");
        txtNationality.setToolTipText("Nhập quốc tịch cho khách hàng nước ngoài");
    }
    
    private void setupLayout() {
        setTitle("Thêm Hóa Đơn Điện");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 700);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin hóa đơn"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Basic information
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Mã hóa đơn: *"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Tên khách hàng: *"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCustomerName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Ngày hóa đơn: *"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtBillDate, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Kiểu khách hàng: *"), gbc);
        gbc.gridx = 1;
        formPanel.add(cmbCustomerType, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Số lượng (kW): *"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtQuantity, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Đơn giá: *"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtUnitPrice, gbc);
        
        // Vietnamese customer fields panel
        pnlVietnameseFields.setLayout(new GridBagLayout());
        pnlVietnameseFields.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng Việt Nam"));
        
        GridBagConstraints gbcViet = new GridBagConstraints();
        gbcViet.insets = new Insets(5, 5, 5, 5);
        gbcViet.anchor = GridBagConstraints.WEST;
        
        gbcViet.gridx = 0; gbcViet.gridy = 0;
        pnlVietnameseFields.add(new JLabel("Loại khách hàng: *"), gbcViet);
        gbcViet.gridx = 1;
        pnlVietnameseFields.add(cmbCustomerCategory, gbcViet);
        
        gbcViet.gridx = 0; gbcViet.gridy = 1;
        pnlVietnameseFields.add(new JLabel("Định mức: *"), gbcViet);
        gbcViet.gridx = 1;
        pnlVietnameseFields.add(txtQuota, gbcViet);
        
        // Foreign customer fields panel
        pnlForeignFields.setLayout(new GridBagLayout());
        pnlForeignFields.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng nước ngoài"));
        
        GridBagConstraints gbcForeign = new GridBagConstraints();
        gbcForeign.insets = new Insets(5, 5, 5, 5);
        gbcForeign.anchor = GridBagConstraints.WEST;
        
        gbcForeign.gridx = 0; gbcForeign.gridy = 0;
        pnlForeignFields.add(new JLabel("Quốc tịch: *"), gbcForeign);
        gbcForeign.gridx = 1;
        pnlForeignFields.add(txtNationality, gbcForeign);
        
        // Add panels to form
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        formPanel.add(pnlVietnameseFields, gbc);
        
        gbc.gridy = 7;
        formPanel.add(pnlForeignFields, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(btnSave);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnCancel);
        
        // Add note panel
        JPanel notePanel = new JPanel();
        notePanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        notePanel.add(new JLabel("* Các trường bắt buộc"));
        
        mainPanel.add(notePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Initially hide customer type specific panels
        pnlVietnameseFields.setVisible(false);
        pnlForeignFields.setVisible(false);
    }
    
    private void setupEventHandlers() {
        cmbCustomerType.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                CustomerTypeItem selectedType = (CustomerTypeItem) cmbCustomerType.getSelectedItem();
                if (selectedType != null) {
                    if ("VIETNAMESE".equals(selectedType.typeName)) {
                        pnlVietnameseFields.setVisible(true);
                        pnlForeignFields.setVisible(false);
                    } else if ("FOREIGN".equals(selectedType.typeName)) {
                        pnlVietnameseFields.setVisible(false);
                        pnlForeignFields.setVisible(true);
                    } else {
                        pnlVietnameseFields.setVisible(false);
                        pnlForeignFields.setVisible(false);
                    }
                } else {
                    pnlVietnameseFields.setVisible(false);
                    pnlForeignFields.setVisible(false);
                }
                revalidate();
                repaint();
            }
        });
        
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveBill();
            }
        });
        
        btnClear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        
        btnCancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    private void loadCustomerTypes() {
        cmbCustomerType.removeAllItems();
        
        if (model != null && model.customerTypes != null) {
            for (CustomerTypeItem type : model.customerTypes) {
                cmbCustomerType.addItem(type);
            }
        }
    }
    
    private void loadCustomerCategories() {
        cmbCustomerCategory.removeAllItems();
        
        if (model != null && model.customerCategories != null) {
            for (CustomerCategoryItem category : model.customerCategories) {
                cmbCustomerCategory.addItem(category);
            }
        }
    }
    
    /**
     * Validate and save the bill
     */
    private void saveBill() {
        try {
            // Validate input
            OpenAddElectricityBillRequestDTO request = validateAndCreateRequest();
            
            // Disable save button during processing
            btnSave.setEnabled(false);
            btnSave.setText("Đang xử lý...");
            
            // Create business components
            MySQLAddElectricityBillDAO addDAO = new MySQLAddElectricityBillDAO();
            AddElectricityBillUseCase addUseCase = new AddElectricityBillUseCase(addDAO);
            AddElectricityBillViewModel addModel = new AddElectricityBillViewModel();
            AddElectricityBillController addController = new AddElectricityBillController(addUseCase, addModel);
            
            // Create result view
            AddElectricityBillResultView resultView = new AddElectricityBillResultView();
            resultView.setModel(addModel);
            addModel.registerSubscriber(resultView);
            
            // Subscribe to model updates for form handling
            addModel.registerSubscriber(new Subscriber() {
                @Override
                public void update() {
                    SwingUtilities.invokeLater(() -> {
                        System.out.println("Model update: success=" + addModel.success + ", isLoading=" + addModel.isLoading + ", message=" + addModel.message);
                        
                        // Re-enable save button
                        btnSave.setEnabled(true);
                        btnSave.setText("Lưu");
                        
                        if (!addModel.isLoading) {
                            System.out.println("Processing result: success=" + addModel.success);
                            if (addModel.success) {
                                System.out.println("Success - showing result view and closing form");
                                // Show result view
                                resultView.setVisible(true);
                                resultView.toFront();
                                resultView.requestFocus();
                                
                                // Close this form
                                dispose();
                            } else {
                                System.out.println("Showing error: " + addModel.message);
                                JOptionPane.showMessageDialog(OpenAddElectricityBillFormView.this, 
                                    addModel.message, "Lỗi", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    });
                }
            });
            
            // Execute add bill
            addController.execute(request);
            
        } catch (IllegalArgumentException e) {
            btnSave.setEnabled(true);
            btnSave.setText("Lưu");
            JOptionPane.showMessageDialog(this, e.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            btnSave.setEnabled(true);
            btnSave.setText("Lưu");
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Validate input and create request DTO
     */
    private OpenAddElectricityBillRequestDTO validateAndCreateRequest() {
        // Basic field validation
        if (txtId.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mã hóa đơn!");
        }
        
        if (txtCustomerName.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên khách hàng!");
        }
        
        if (txtBillDate.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập ngày hóa đơn!");
        }
        
        if (cmbCustomerType.getSelectedItem() == null) {
            throw new IllegalArgumentException("Vui lòng chọn kiểu khách hàng!");
        }
        
        if (txtQuantity.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập số lượng!");
        }
        
        if (txtUnitPrice.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đơn giá!");
        }
        
        // Validate date
        Date billDate;
        try {
            billDate = dateFormat.parse(txtBillDate.getText().trim());
        } catch (ParseException ex) {
            throw new IllegalArgumentException("Ngày không hợp lệ! Định dạng: dd/MM/yyyy");
        }
        
        // Validate numeric fields
        double quantity, unitPrice;
        try {
            quantity = Double.parseDouble(txtQuantity.getText().trim());
            if (quantity <= 0) {
                throw new IllegalArgumentException("Số lượng phải lớn hơn 0!");
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Số lượng phải là số hợp lệ!");
        }
        
        try {
            unitPrice = Double.parseDouble(txtUnitPrice.getText().trim());
            if (unitPrice <= 0) {
                throw new IllegalArgumentException("Đơn giá phải lớn hơn 0!");
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Đơn giá phải là số hợp lệ!");
        }
        
        CustomerTypeItem selectedType = (CustomerTypeItem) cmbCustomerType.getSelectedItem();
        
        // Validate customer type specific fields
        Integer customerCategoryId = null;
        Double quota = null;
        String nationality = null;
        
        if ("VIETNAMESE".equals(selectedType.typeName)) {
            if (cmbCustomerCategory.getSelectedItem() == null) {
                throw new IllegalArgumentException("Vui lòng chọn loại khách hàng Việt Nam!");
            }
            
            if (txtQuota.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Vui lòng nhập định mức!");
            }
            
            try {
                quota = Double.parseDouble(txtQuota.getText().trim());
                if (quota <= 0) {
                    throw new IllegalArgumentException("Định mức phải lớn hơn 0!");
                }
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Định mức phải là số hợp lệ!");
            }
            
            CustomerCategoryItem selectedCategory = (CustomerCategoryItem) cmbCustomerCategory.getSelectedItem();
            customerCategoryId = Integer.parseInt(selectedCategory.id);
            
        } else if ("FOREIGN".equals(selectedType.typeName)) {
            if (txtNationality.getText().trim().isEmpty()) {
                throw new IllegalArgumentException("Vui lòng nhập quốc tịch!");
            }
            nationality = txtNationality.getText().trim();
        }
        
        // Create request DTO
        return new OpenAddElectricityBillRequestDTO(
            txtId.getText().trim(),
            txtCustomerName.getText().trim(),
            billDate,
            Integer.parseInt(selectedType.id),
            customerCategoryId,
            quota,
            nationality,
            quantity,
            unitPrice
        );
    }
    
    /**
     * Clear all form fields
     */
    private void clearForm() {
        txtId.setText("");
        txtCustomerName.setText("");
        txtBillDate.setText(dateFormat.format(new Date()));
        cmbCustomerType.setSelectedIndex(-1);
        cmbCustomerCategory.setSelectedIndex(-1);
        txtQuantity.setText("");
        txtUnitPrice.setText("");
        txtQuota.setText("");
        txtNationality.setText("");
        pnlVietnameseFields.setVisible(false);
        pnlForeignFields.setVisible(false);
        revalidate();
        repaint();
    }
    
    /**
     * Set the model and register as subscriber
     */
    public void setModel(OpenAddElectricityBillFormModel model) {
        // Unregister from previous model if exists
        if (this.model != null) {
            this.model.registerSubscriber(this); // FIXED: Correct method call
        }
        
        this.model = model;
        if (model != null) {
            model.registerSubscriber(this);
        }
    }
    
    @Override
    public void update() {
        loadCustomerTypes();
        loadCustomerCategories();
        this.setVisible(true);
    }
    
    @Override
    public void dispose() {
        // Unregister from model
        if (model != null) {
            model.registerSubscriber(this); // FIXED: Correct method call
        }
        super.dispose();
    }
}