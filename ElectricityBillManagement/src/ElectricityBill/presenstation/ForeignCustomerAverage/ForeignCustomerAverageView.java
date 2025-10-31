package ElectricityBill.presenstation.ForeignCustomerAverage;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import ElectricityBill.presenstation.Subscriber;

public class ForeignCustomerAverageView extends JDialog implements Subscriber {
    private JLabel lblTotalCustomers;
    private JLabel lblTotalAmount;
    private JLabel lblAverageAmount;
    private JButton btnClose;
    private ForeignCustomerAverageViewModel viewModel;
    private ForeignCustomerAverageViewController controller;
    
    public ForeignCustomerAverageView(JFrame parent) {
        super(parent, "Trung Bình Thành Tiền - Khách Hàng Nước Ngoài", true);
        setSize(500, 300);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initComponents();
        layoutComponents();
        bindEvents();
    }
    
    private void initComponents() {
        lblTotalCustomers = new JLabel("0");
        lblTotalAmount = new JLabel("0.00 VND");
        lblAverageAmount = new JLabel("0.00 VND");
        btnClose = new JButton("Đóng");
        
        // Set font for values
        Font valueFont = new Font(Font.SANS_SERIF, Font.BOLD, 16);
        lblTotalCustomers.setFont(valueFont);
        lblTotalAmount.setFont(valueFont);
        lblAverageAmount.setFont(valueFont);
    }
    
    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Title panel
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("TRUNG BÌNH THÀNH TIỀN - KHÁCH HÀNG NƯỚC NGOÀI", SwingConstants.CENTER);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // Content panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Total customers row
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
        contentPanel.add(new JLabel("Tổng số khách hàng:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        contentPanel.add(lblTotalCustomers, gbc);
        
        // Total amount row
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.EAST;
        contentPanel.add(new JLabel("Tổng thành tiền:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        contentPanel.add(lblTotalAmount, gbc);
        
        // Average amount row
        gbc.gridx = 0; gbc.gridy = 2; gbc.anchor = GridBagConstraints.EAST;
        contentPanel.add(new JLabel("Trung bình thành tiền:"), gbc);
        gbc.gridx = 1; gbc.anchor = GridBagConstraints.WEST;
        contentPanel.add(lblAverageAmount, gbc);
        
        add(contentPanel, BorderLayout.CENTER);
        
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
    
    public void setViewModel(ForeignCustomerAverageViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.registerSubscriber(this);
    }
    
    public void setController(ForeignCustomerAverageViewController controller) {
        this.controller = controller;
    }
    
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            if (viewModel.viewItem != null) {
                lblTotalCustomers.setText(viewModel.viewItem.totalCustomers + " khách hàng");
                lblTotalAmount.setText(viewModel.viewItem.formattedTotalAmount);
                lblAverageAmount.setText(viewModel.viewItem.formattedAverageAmount);
            }
        });
    }
    
    public void executeCalculation() {
        if (controller != null) {
            controller.execute();
        }
    }
}