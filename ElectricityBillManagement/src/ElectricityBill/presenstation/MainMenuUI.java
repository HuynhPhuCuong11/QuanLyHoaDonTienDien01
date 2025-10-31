package ElectricityBill.presenstation;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuUI extends JFrame {
    private MainMenuController controller;

    public MainMenuUI(MainMenuController controller) {
        this.controller = controller;
        setTitle("Electricity Bill Management - Main Menu");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        JButton viewBillsButton = new JButton("Xem danh sách khách hàng");
        viewBillsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controller.handleMenuSelection("view_customers");
                setVisible(false); // Ẩn MainMenuUI khi mở giao diện khác
            }
        });
        panel.add(viewBillsButton);
        add(panel);
    }
}