package ElectricityBill.presenstation.OpenEditElectricityBill;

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

import ElectricityBill.business.EditElectricityBill.EditElectricityBillUseCase;
import ElectricityBill.business.OpenEditElectricityBill.OpenEditElectricityBillRequestDTO;
import ElectricityBill.business.OpenAddElectricityBill.CustomerCategory;
import ElectricityBill.business.OpenAddElectricityBill.CustomerType;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillFormUseCase;
import ElectricityBill.persistence.EditElectricityBill.EditElectricityBillDAOGateway;
import ElectricityBill.persistence.EditElectricityBill.MySQLEditElectricityBillDAO;
import ElectricityBill.persistence.OpenAddElectricityBillForm.MySQLOpenAddElectricityBillFormDAO;
import ElectricityBill.presenstation.Subscriber;
import ElectricityBill.presenstation.EditElectricityBill.EditElectricityBillController;
import ElectricityBill.presenstation.EditElectricityBill.EditElectricityBillResultView;
import ElectricityBill.presenstation.EditElectricityBill.EditElectricityBillViewModel;
import ElectricityBill.presenstation.OpenAddElectricityBillForm.CustomerCategoryItem;
import ElectricityBill.presenstation.OpenAddElectricityBillForm.CustomerTypeItem;
import ElectricityBill.presenstation.OpenEditElectricityBill.OpenEditElectricityBillFormModel;

/**
 * View for the Edit Electricity Bill form
 * Handles user input and displays the form for editing electricity bills
 */
public class EditElectricityBillFormView extends JFrame implements Subscriber {
    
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
    private JButton btnReset;
    
    // Model reference
    private OpenEditElectricityBillFormModel model;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // Original bill data for reset functionality
    private OpenEditElectricityBillRequestDTO originalBillData;
    
    public EditElectricityBillFormView() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadStaticData();
    }
    
    private void initializeComponents() {
        txtId = new JTextField(20);
        txtId.setEditable(false); // ID should not be editable
        txtCustomerName = new JTextField(20);
        txtBillDate = new JTextField(20);
        cmbCustomerType = new JComboBox<CustomerTypeItem>();
        cmbCustomerCategory = new JComboBox<CustomerCategoryItem>();
        txtQuantity = new JTextField(20);
        txtUnitPrice = new JTextField(20);
        txtQuota = new JTextField(20);
        txtNationality = new JTextField(20);
        
        btnSave = new JButton("Cập nhật");
        btnCancel = new JButton("Hủy");
        btnReset = new JButton("Khôi phục");
        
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
        
        // Set tooltips
        txtId.setToolTipText("Mã hóa đơn (không thể thay đổi)");
        txtCustomerName.setToolTipText("Nhập tên khách hàng (tối đa 100 ký tự)");
        txtBillDate.setToolTipText("Nhập ngày theo định dạng dd/MM/yyyy");
        txtQuantity.setToolTipText("Nhập số lượng điện tiêu thụ (kW)");
        txtUnitPrice.setToolTipText("Nhập đơn giá");
        txtQuota.setToolTipText("Nhập định mức cho khách hàng Việt Nam");
        txtNationality.setToolTipText("Nhập quốc tịch cho khách hàng nước ngoài");
    }
    
    private void setupLayout() {
        setTitle("Sửa Hóa Đơn Điện");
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
        formPanel.add(new JLabel("Mã hóa đơn:"), gbc);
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
        buttonPanel.add(btnReset);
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
                updateBill();
            }
        });
        
        btnReset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetToOriginalData();
            }
        });
        
        btnCancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    /**
     * Load static data (customer types and categories)
     */
    private void loadStaticData() {
        try {
            // Load customer types and categories from database
            MySQLOpenAddElectricityBillFormDAO dao = new MySQLOpenAddElectricityBillFormDAO();
            OpenAddElectricityBillFormUseCase useCase = new OpenAddElectricityBillFormUseCase(dao);
            
            // Execute to get data
            var formData = useCase.execute();
            
            // Load customer types
            cmbCustomerType.removeAllItems();
            for (CustomerType type : formData.customerTypes) {
                CustomerTypeItem item = new CustomerTypeItem();
                item.id = String.valueOf(type.getId());
                item.typeName = type.getTypeName();
                item.displayName = type.getDisplayName();
                cmbCustomerType.addItem(item);
            }
            
            // Load customer categories
            cmbCustomerCategory.removeAllItems();
            for (CustomerCategory category : formData.customerCategories) {
                CustomerCategoryItem item = new CustomerCategoryItem();
                item.id = String.valueOf(category.getId());
                item.categoryName = category.getCategoryName();
                item.displayName = category.getDisplayName();
                cmbCustomerCategory.addItem(item);
            }
            
            dao.close();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Populate form with bill data
     */
    private void populateForm(OpenEditElectricityBillRequestDTO billData) {
        if (billData == null) return;
        
        // Store original data for reset functionality
        this.originalBillData = billData;
        
        // Fill basic fields
        txtId.setText(billData.id != null ? billData.id : "");
        txtCustomerName.setText(billData.customerName != null ? billData.customerName : "");
        txtBillDate.setText(billData.billDate != null ? dateFormat.format(billData.billDate) : "");
        txtQuantity.setText(String.valueOf(billData.quantityKW));
        txtUnitPrice.setText(String.valueOf(billData.unitPrice));
        
        // Set customer type
        selectCustomerType(billData.customerTypeId);
        
        // Set customer type specific fields
        if (billData.customerTypeId == 1) { // Vietnamese
            selectCustomerCategory(billData.customerCategoryId);
            txtQuota.setText(billData.quota != null ? String.valueOf(billData.quota) : "");
            txtNationality.setText("");
        } else if (billData.customerTypeId == 2) { // Foreign
            txtNationality.setText(billData.nationality != null ? billData.nationality : "");
            txtQuota.setText("");
            cmbCustomerCategory.setSelectedIndex(-1);
        }
    }
    
    /**
     * Select customer type in combo box
     */
    private void selectCustomerType(int customerTypeId) {
        for (int i = 0; i < cmbCustomerType.getItemCount(); i++) {
            CustomerTypeItem item = cmbCustomerType.getItemAt(i);
            if (Integer.parseInt(item.id) == customerTypeId) {
                cmbCustomerType.setSelectedIndex(i);
                break;
            }
        }
    }
    
    /**
     * Select customer category in combo box
     */
    private void selectCustomerCategory(Integer customerCategoryId) {
        if (customerCategoryId == null) {
            cmbCustomerCategory.setSelectedIndex(-1);
            return;
        }
        
        for (int i = 0; i < cmbCustomerCategory.getItemCount(); i++) {
            CustomerCategoryItem item = cmbCustomerCategory.getItemAt(i);
            if (Integer.parseInt(item.id) == customerCategoryId) {
                cmbCustomerCategory.setSelectedIndex(i);
                break;
            }
        }
    }
    
    /**
     * Reset form to original data
     */
    private void resetToOriginalData() {
        if (originalBillData != null) {
            populateForm(originalBillData);
        }
    }
    
    /**
     * Validate and update the bill
     */
    private void updateBill() {
        try {
            // Validate input
            OpenEditElectricityBillRequestDTO request = validateAndCreateRequest();
            
            // Disable save button during processing
            btnSave.setEnabled(false);
            btnSave.setText("Đang xử lý...");
            
            // Create business components - FIX: Properly initialize DAO
            EditElectricityBillDAOGateway daoGateway = new MySQLEditElectricityBillDAO();
            EditElectricityBillUseCase editUseCase = new EditElectricityBillUseCase(daoGateway);
            EditElectricityBillViewModel editModel = new EditElectricityBillViewModel();
            EditElectricityBillController editController = new EditElectricityBillController(editUseCase, editModel);
            
            // Create result view
            EditElectricityBillResultView resultView = new EditElectricityBillResultView();
            resultView.setModel(editModel);
            editModel.registerSubscriber(resultView);
            
            // Subscribe to model updates for form handling
            editModel.registerSubscriber(new Subscriber() {
                @Override
                public void update() {
                    // Re-enable save button
                    btnSave.setEnabled(true);
                    btnSave.setText("Cập nhật");
                    
                    if (!editModel.isLoading) {
                        if (editModel.success) {
                            // Show result view
                            resultView.showResult();
                            
                            // Show success message
                            
                            
                            // Auto-close form after success
                            SwingUtilities.invokeLater(() -> {
                                dispose();
                            });
                        } else {
                            // Show error message
                            JOptionPane.showMessageDialog(EditElectricityBillFormView.this, 
                                editModel.message, "Lỗi", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            });
            
            // Execute edit bill
            editController.execute(request);
            
        } catch (IllegalArgumentException e) {
            btnSave.setEnabled(true);
            btnSave.setText("Cập nhật");
            JOptionPane.showMessageDialog(this, e.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            btnSave.setEnabled(true);
            btnSave.setText("Cập nhật");
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Validate input and create request DTO
     */
    private OpenEditElectricityBillRequestDTO validateAndCreateRequest() {
        // Basic field validation
        if (txtId.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã hóa đơn không được để trống!");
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
        OpenEditElectricityBillRequestDTO request = new OpenEditElectricityBillRequestDTO();
        request.id = txtId.getText().trim();
        request.customerName = txtCustomerName.getText().trim();
        request.billDate = billDate;
        request.customerTypeId = Integer.parseInt(selectedType.id);
        request.customerCategoryId = customerCategoryId;
        request.quota = quota;
        request.nationality = nationality;
        request.quantityKW = quantity;
        request.unitPrice = unitPrice;
        
        return request;
    }
    
    /**
     * Set the model and register as subscriber
     */
    public void setModel(OpenEditElectricityBillFormModel model) {
        // Unregister from previous model if exists
        if (this.model != null) {
            this.model.removeSubscriber(this);
        }
        
        this.model = model;
        if (model != null) {
            model.registerSubscriber(this);
        }
    }
    
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            if (model != null && model.billData != null) {
                populateForm(model.billData);
                setVisible(true);
                toFront();
            } else if (model != null && !model.success) {
                JOptionPane.showMessageDialog(this, 
                    model.message, "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    @Override
    public void dispose() {
        // Unregister from model
        if (model != null) {
            model.removeSubscriber(this);
        }
        super.dispose();
    }
}