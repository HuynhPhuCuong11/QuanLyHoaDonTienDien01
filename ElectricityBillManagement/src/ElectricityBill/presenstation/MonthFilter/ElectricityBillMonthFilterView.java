package ElectricityBill.presenstation.MonthFilter;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import ElectricityBill.presenstation.Subscriber;

public class ElectricityBillMonthFilterView extends JDialog implements Subscriber {
    private JSpinner spnMonth, spnYear;
    private JButton btnFilter, btnClose, btnExport;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblSummary, lblStatus;
    private ElectricityBillMonthFilterViewModel viewModel;
    private ElectricityBillMonthFilterController controller;
    
    public ElectricityBillMonthFilterView(JFrame parent) {
        super(parent, "Xem Hóa Đơn Theo Tháng", true);
        setSize(1000, 600);
        setLocationRelativeTo(parent);
        
        initComponents();
        layoutComponents();
        bindEvents();
    }
    
    private void initComponents() {
        // Month and year selectors
        spnMonth = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        spnYear = new JSpinner(new SpinnerNumberModel(2024, 2000, 2050, 1));
        
        // Buttons
        btnFilter = new JButton("Lọc");
        btnClose = new JButton("Đóng");
        btnExport = new JButton("Xuất Excel");
        
        // Table
        String[] columns = {"STT", "Mã HĐ", "Tên khách hàng", "Ngày", "Loại KH", 
                           "Số lượng", "Đơn giá", "Thành tiền", "Thông tin thêm"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Labels
        lblSummary = new JLabel("Chưa có dữ liệu");
        lblSummary.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        lblStatus = new JLabel("Sẵn sàng");
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Top panel - Filter controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Tháng:"));
        topPanel.add(spnMonth);
        topPanel.add(new JLabel("Năm:"));
        topPanel.add(spnYear);
        topPanel.add(btnFilter);
        topPanel.add(btnExport);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel - Table
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Bottom panel - Summary and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryPanel.add(new JLabel("Tóm tắt: "));
        summaryPanel.add(lblSummary);
        bottomPanel.add(summaryPanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnClose);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(lblStatus);
        bottomPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void bindEvents() {
        // Filter button
        btnFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performFilter();
            }
        });
        
        // Close button
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Export button
        btnExport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performExport();
            }
        });
    }
    
    private void performFilter() {
        if (controller != null) {
            int month = (Integer) spnMonth.getValue();
            int year = (Integer) spnYear.getValue();
            
            lblStatus.setText("Đang lọc dữ liệu tháng " + month + "/" + year + "...");
            btnFilter.setEnabled(false);
            
            // Execute filter in background thread to avoid UI blocking
            SwingUtilities.invokeLater(() -> {
                try {
                    controller.execute(month, year);
                } finally {
                    btnFilter.setEnabled(true);
                }
            });
        } else {
            JOptionPane.showMessageDialog(this, 
                "Controller chưa được thiết lập!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void performExport() {
        if (viewModel == null || !viewModel.hasData()) {
            JOptionPane.showMessageDialog(this, 
                "Không có dữ liệu để xuất!", 
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // TODO: Implement Excel export functionality
        JOptionPane.showMessageDialog(this, 
            "Chức năng xuất Excel sẽ được triển khai sau!", 
            "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void setViewModel(ElectricityBillMonthFilterViewModel viewModel) {
        if (this.viewModel != null) {
            this.viewModel.removeSubscriber(this);
        }
        this.viewModel = viewModel;
        if (this.viewModel != null) {
            this.viewModel.registerSubscriber(this);
        }
    }
    
    public void setController(ElectricityBillMonthFilterController controller) {
        this.controller = controller;
    }
    
    /**
     * Set initial month and year values
     * @param month Month (1-12)
     * @param year Year
     */
    public void setInitialValues(int month, int year) {
        spnMonth.setValue(month);
        spnYear.setValue(year);
    }
    
    private void updateTable() {
        tableModel.setRowCount(0);
        
        if (viewModel != null && viewModel.listItem != null) {
            for (ElectricityBillMonthFilterViewItem item : viewModel.listItem) {
                Object[] row = {
                    item.stt,
                    item.id,
                    item.customerName,
                    item.billDate,
                    item.customerType,
                    item.quantityKW,
                    item.unitPrice,
                    item.totalAmount,
                    item.additionalInfo
                };
                tableModel.addRow(row);
            }
        }
    }
    
    private void updateSummary() {
        if (viewModel != null) {
            lblSummary.setText(viewModel.getSummaryInfo());
        } else {
            lblSummary.setText("Chưa có dữ liệu");
        }
    }
    
    private void updateStatus() {
        if (viewModel != null) {
            if (viewModel.success) {
                if (viewModel.hasData()) {
                    lblStatus.setText("Đã tìm thấy " + viewModel.totalBills + " hóa đơn");
                } else {
                    lblStatus.setText("Không tìm thấy hóa đơn nào trong tháng này");
                }
            } else {
                lblStatus.setText("Lỗi: " + viewModel.message);
            }
        } else {
            lblStatus.setText("Sẵn sàng");
        }
    }
    
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            updateTable();
            updateSummary();
            updateStatus();
        });
    }
}