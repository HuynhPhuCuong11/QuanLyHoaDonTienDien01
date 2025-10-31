package ElectricityBill.presenstation.SearchBills;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import ElectricityBill.presenstation.Subscriber;

public class SearchElectricityBillView extends JDialog implements Subscriber {
    private JTextField txtKeyword;
    private JButton btnSearch, btnClose;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblStatus;
    private SearchElectricityBillViewModel viewModel;
    private SearchElectricityBillViewController controller;
    
    public SearchElectricityBillView(JFrame parent) {
        super(parent, "Tìm Kiếm Hóa Đơn Điện", true);
        setSize(1200, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initComponents();
        layoutComponents();
        bindEvents();
    }
    
    private void initComponents() {
        txtKeyword = new JTextField(30);
        btnSearch = new JButton("Tìm kiếm");
        btnClose = new JButton("Đóng");
        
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
        
        lblStatus = new JLabel("Nhập từ khóa để tìm kiếm (Mã HĐ, Tên KH, Quốc tịch)");
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtKeyword);
        searchPanel.add(btnSearch);
        
        add(searchPanel, BorderLayout.NORTH);
        
        // Center panel with table
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnClose);
        
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void bindEvents() {
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performSearch();
            }
        });
        
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Enter key on text field triggers search
        txtKeyword.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {}
        });
    }
    
    private void performSearch() {
        String keyword = txtKeyword.getText().trim();
        
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng nhập từ khóa để tìm kiếm!", 
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            txtKeyword.requestFocus();
            return;
        }
        
        if (controller != null) {
            lblStatus.setText("Đang tìm kiếm...");
            controller.execute(keyword);
        }
    }
    
    public void setViewModel(SearchElectricityBillViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.registerSubscriber(this);
    }
    
    public void setController(SearchElectricityBillViewController controller) {
        this.controller = controller;
    }
    
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            if (viewModel.listItems != null) {
                showSearchResults();
                String resultCount = String.valueOf(viewModel.listItems.size());
                lblStatus.setText("Tìm thấy " + resultCount + " kết quả cho từ khóa: \"" + viewModel.searchKeyword + "\"");
            }
        });
    }
    
    private void showSearchResults() {
        tableModel.setRowCount(0);
        for (SearchElectricityBillViewItem item : viewModel.listItems) {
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
    
    public void setInitialKeyword(String keyword) {
        txtKeyword.setText(keyword);
    }
}