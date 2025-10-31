package ElectricityBill.presenstation.CustomerSummary;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import ElectricityBill.presenstation.Subscriber;

public class CustomerSummaryView extends JDialog implements Subscriber {
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnClose;
    private CustomerSummaryViewModel viewModel;
    private CustomerSummaryViewController controller;
    
    public CustomerSummaryView(JFrame parent) {
        super(parent, "Tổng Số Lượng Từng Loại Khách Hàng", true);
        setSize(800, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initComponents();
        layoutComponents();
        bindEvents();
    }
    
    private void initComponents() {
        // Table
        String[] columns = {"STT", "Loại KH", "Phân Loại", "Số Lượng", "Tổng Thành Tiền"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        btnClose = new JButton("Đóng");
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Center panel with table
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnClose);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void bindEvents() {
        btnClose.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }
    
    public void setViewModel(CustomerSummaryViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.registerSubscriber(this);
    }
    
    public void setController(CustomerSummaryViewController controller) {
        this.controller = controller;
    }
    
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            if (viewModel.listItems != null) {
                showList();
            }
        });
    }
    
    private void showList() {
        tableModel.setRowCount(0);
        for (CustomerSummaryViewItem item : viewModel.listItems) {
            Object[] row = {
                item.stt,
                item.customerType,
                item.customerCategory,
                item.totalCount,
                item.formattedTotalAmount
            };
            tableModel.addRow(row);
        }
    }
    
    public void executeCalculation() {
        if (controller != null) {
            controller.execute();
        }
    }
}