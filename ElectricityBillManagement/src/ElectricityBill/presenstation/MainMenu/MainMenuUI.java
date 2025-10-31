package ElectricityBill.presenstation.MainMenu;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import ElectricityBill.business.ElectricityBillListViewUseCase;
import ElectricityBill.business.DeleteElectricityBill.DeleteElectricityBillUseCase;
import ElectricityBill.business.DeleteElectricityBill.DeleteElectricityBillViewDTO;
import ElectricityBill.business.OpenAddElectricityBill.OpenAddElectricityBillFormUseCase;
import ElectricityBill.business.MonthFilter.ElectricityBillMonthFilterUseCase;
import ElectricityBill.persistence.MySQLElectricityBillListViewDAO;
import ElectricityBill.persistence.DeleteElectricityBill.MySQLDeleteElectricityBillDAO;
import ElectricityBill.persistence.OpenAddElectricityBillForm.MySQLOpenAddElectricityBillFormDAO;
import ElectricityBill.persistence.MonthFilter.MySQLElectricityBillMonthFilterDAO;
import ElectricityBill.presenstation.DeleteElectricityBill.DeleteElectricityBillFormController;
import ElectricityBill.presenstation.DeleteElectricityBill.DeleteElectricityBillFormModel;
import ElectricityBill.presenstation.DeleteElectricityBill.DeleteElectricityBillResultView;
import ElectricityBill.presenstation.OpenAddElectricityBillForm.OpenAddElectricityBillFormController;
import ElectricityBill.presenstation.OpenAddElectricityBillForm.OpenAddElectricityBillFormModel;
import ElectricityBill.presenstation.OpenAddElectricityBillForm.OpenAddElectricityBillFormView;
import ElectricityBill.presenstation.MonthFilter.ElectricityBillMonthFilterView;
import ElectricityBill.presenstation.MonthFilter.ElectricityBillMonthFilterViewModel;
import ElectricityBill.presenstation.MonthFilter.ElectricityBillMonthFilterController;
import ElectricityBill.business.OpenEditElectricityBill.OpenEditElectricityBillUseCase;
import ElectricityBill.persistence.OpenEditElectricityBill.MySQLOpenEditElectricityBillDAO;
import ElectricityBill.presenstation.OpenEditElectricityBill.EditElectricityBillFormView;
import ElectricityBill.presenstation.OpenEditElectricityBill.OpenEditElectricityBillFormController;
import ElectricityBill.presenstation.OpenEditElectricityBill.OpenEditElectricityBillFormModel;
import ElectricityBill.business.ForeignCustomerAverage.ForeignCustomerAverageFactory;
import ElectricityBill.business.CustomerSummary.CustomerSummaryFactory;
import ElectricityBill.business.SearchBills.SearchElectricityBillFactory;
import ElectricityBill.business.ForeignCustomerAverage.ForeignCustomerAverageCalculationUseCase;
import ElectricityBill.business.CustomerSummary.CustomerSummaryUseCase;
import ElectricityBill.business.SearchBills.SearchElectricityBillUseCase;
import ElectricityBill.presenstation.ForeignCustomerAverage.ForeignCustomerAverageView;
import ElectricityBill.presenstation.ForeignCustomerAverage.ForeignCustomerAverageViewModel;
import ElectricityBill.presenstation.ForeignCustomerAverage.ForeignCustomerAverageViewController;
import ElectricityBill.presenstation.BillListViewUI;
import ElectricityBill.presenstation.ElectricityBillListViewController;
import ElectricityBill.presenstation.ElectricityBillViewModel;
import ElectricityBill.presenstation.CustomerSummary.CustomerSummaryView;
import ElectricityBill.presenstation.CustomerSummary.CustomerSummaryViewModel;
import ElectricityBill.presenstation.CustomerSummary.CustomerSummaryViewController;
import ElectricityBill.presenstation.SearchBills.SearchElectricityBillView;
import ElectricityBill.presenstation.SearchBills.SearchElectricityBillViewModel;
import ElectricityBill.presenstation.SearchBills.SearchElectricityBillViewController;

/**
 * Main UI - Giao diện chính chứa các chức năng điều khiển
 * và nhúng BillListViewUI để hiển thị danh sách hóa đơn
 */
public class MainMenuUI extends JFrame {
    private JTextField txtSearch;
    private JButton btnAdd, btnEdit, btnDelete, btnSearch, btnRefresh, btnAverage, btnTotal;
    private JSpinner spnMonth, spnYear;
    private JButton btnShowMonth;
    private JLabel lblStatus;
    
    // Nhúng BillListViewUI
    private BillListViewUI billListView;
    private ElectricityBillViewModel viewModel;
    
    public MainMenuUI() {
        super("Quản lý Hóa đơn Tiền điện");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 600);
        setLocationRelativeTo(null);

        initComponents();
        layoutComponents();
        bindEvents();
        
        // Khởi tạo và load dữ liệu ban đầu
        initializeData();
    }

    private void initComponents() {
        // Search panel components
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Tìm kiếm");
        btnRefresh = new JButton("Tải lại");

        // Month filter components - Set default values to current month/year
        LocalDate now = LocalDate.now();
        spnMonth = new JSpinner(new SpinnerNumberModel(now.getMonthValue(), 1, 12, 1));
        spnYear = new JSpinner(new SpinnerNumberModel(now.getYear(), 2000, 2050, 1));
        btnShowMonth = new JButton("Xem theo tháng");

        // Action buttons
        btnAdd = new JButton("Thêm");
        btnEdit = new JButton("Sửa");
        btnDelete = new JButton("Xóa");
        btnAverage = new JButton("Trung Bình");
        btnTotal = new JButton("Tổng");

        // Status label
        lblStatus = new JLabel("Sẵn sàng");
        
        // Khởi tạo ViewModel và BillListViewUI
        viewModel = new ElectricityBillViewModel();
        billListView = new BillListViewUI();
        billListView.setViewModel(viewModel);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());

        // Top panel - Control panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Tìm kiếm:"));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(new JLabel("Tháng:"));
        topPanel.add(spnMonth);
        topPanel.add(new JLabel("Năm:"));
        topPanel.add(spnYear);
        topPanel.add(btnShowMonth);
        topPanel.add(new JSeparator(SwingConstants.VERTICAL));
        topPanel.add(btnRefresh);

        add(topPanel, BorderLayout.NORTH);

        // Center panel - Nhúng BillListViewUI - FIX: Thêm billListView như một component thông thường
        // Thay vì sử dụng getRootPane() hoặc getContentPane(), ta sử dụng chính billListView
        add(billListView, BorderLayout.CENTER);

        // Bottom panel - Action buttons and status
        JPanel bottomPanel = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnAverage);
        buttonPanel.add(btnTotal);
        
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void bindEvents() {
        // Add button event handler
        btnAdd.addActionListener(e -> openAddBillForm());
        
        // Edit button event handler
        btnEdit.addActionListener(e -> openEditBillForm());
        
        // Delete button event handler
        btnDelete.addActionListener(e -> deleteBill());
        
        // Refresh button event handler
        btnRefresh.addActionListener(e -> {
            refreshList();
            lblStatus.setText("Đã tải lại danh sách");
        });
        
        // Search button event handler
        btnSearch.addActionListener(e -> performDirectSearch());
        
        // Show month button event handler
        btnShowMonth.addActionListener(e -> {
            int month = (Integer) spnMonth.getValue();
            int year = (Integer) spnYear.getValue();
            openMonthFilterForm(month, year);
        });
        
        // Average button event handler
        btnAverage.addActionListener(e -> openForeignCustomerAverageCalculation());
        
        // Total button event handler
        btnTotal.addActionListener(e -> openCustomerSummary());
        
        // Enter key trong search field
        txtSearch.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {}
            
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performDirectSearch();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {}
        });
    }
    
    /**
     * Khởi tạo và load dữ liệu ban đầu
     */
    private void initializeData() {
        try {
            MySQLElectricityBillListViewDAO listViewDAO = new MySQLElectricityBillListViewDAO();
            ElectricityBillListViewUseCase listViewUseCase = new ElectricityBillListViewUseCase(listViewDAO);
            ElectricityBillListViewController listViewController = 
                new ElectricityBillListViewController(viewModel, listViewUseCase);
            listViewController.execute();
            lblStatus.setText("Đã load dữ liệu thành công");
        } catch (Exception e) {
            lblStatus.setText("Lỗi khi load dữ liệu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi load dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Mở form thêm hóa đơn mới
     */
    private void openAddBillForm() {
        try {
            // Create Model
            OpenAddElectricityBillFormModel model = new OpenAddElectricityBillFormModel();
            
            // Create Controller using factory pattern
            OpenAddElectricityBillFormController controller = new OpenAddElectricityBillFormController(model);
            
            // Create View
            OpenAddElectricityBillFormView view = new OpenAddElectricityBillFormView();
            view.setModel(model);
            
            view.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                    // Refresh danh sách sau khi form đóng
                    SwingUtilities.invokeLater(() -> {
                        refreshList();
                        lblStatus.setText("Danh sách đã được làm mới");
                    });
                }
            });
            
            // Execute to load data and show form
            controller.execute();
            
            lblStatus.setText("Đã mở form thêm hóa đơn");
            
        } catch (Exception e) {
            lblStatus.setText("Lỗi: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi mở form thêm hóa đơn: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Mở form sửa hóa đơn
     */
    private void openEditBillForm() {
        try {
            // Lấy ID hóa đơn được chọn từ BillListViewUI
            String selectedBillId = billListView.getSelectedBillId();
            if (selectedBillId == null) {
                JOptionPane.showMessageDialog(this, 
                    "Vui lòng chọn một hóa đơn để sửa!", 
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Create DAO for open edit
            MySQLOpenEditElectricityBillDAO openEditDAO = new MySQLOpenEditElectricityBillDAO();
            
            // Create Use Case for open edit
            OpenEditElectricityBillUseCase openEditUseCase = new OpenEditElectricityBillUseCase(openEditDAO);
            
            // Create Model for open edit
            OpenEditElectricityBillFormModel openEditModel = new OpenEditElectricityBillFormModel();
            
            // Create Controller for open edit
            OpenEditElectricityBillFormController openEditController = 
                new OpenEditElectricityBillFormController(openEditUseCase, openEditModel);
            
            // Create Edit Form View
            EditElectricityBillFormView editFormView = new EditElectricityBillFormView();
            editFormView.setModel(openEditModel);
            
            editFormView.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                    // Refresh danh sách sau khi form đóng
                    SwingUtilities.invokeLater(() -> {
                        refreshList();
                        lblStatus.setText("Danh sách đã được làm mới");
                    });
                }
            });
            
            // Execute to load bill data and show form
            openEditController.execute(selectedBillId);
            
            lblStatus.setText("Đã mở form sửa hóa đơn: " + selectedBillId);
            
        } catch (ClassNotFoundException | SQLException e) {
            lblStatus.setText("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            lblStatus.setText("Lỗi: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Xóa hóa đơn được chọn
     */
    private void deleteBill() {
        String selectedBillId = billListView.getSelectedBillId();
        if (selectedBillId == null) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn một hóa đơn để xóa!", 
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Tạo Model và View TRƯỚC KHI thực hiện xóa
            DeleteElectricityBillFormModel deleteModel = new DeleteElectricityBillFormModel();
            DeleteElectricityBillResultView deleteView = new DeleteElectricityBillResultView();
            deleteView.setModel(deleteModel);
            
            // Tạo DeleteElectricityBillUseCase
            MySQLDeleteElectricityBillDAO deleteDAO = new MySQLDeleteElectricityBillDAO();
            DeleteElectricityBillUseCase deleteUseCase = new DeleteElectricityBillUseCase(deleteDAO);
            
            // Tạo DeleteElectricityBillFormController
            DeleteElectricityBillFormController deleteController = new DeleteElectricityBillFormController(deleteUseCase);
            
            // Thực hiện xóa
            lblStatus.setText("Đang xóa hóa đơn: " + selectedBillId + "...");
            DeleteElectricityBillViewDTO result = deleteController.deleteElectricityBill(selectedBillId);
            
            // Set kết quả vào model
            deleteModel.setDeleteResult(
                result.isDeleted,
                result.isDeleted ? result.resultMessage : result.errorMessage,
                null
            );
            
            // Hiển thị view kết quả
            deleteView.setVisible(true);
            
            // Cập nhật trạng thái
            lblStatus.setText(result.isDeleted ? result.resultMessage : "Lỗi: " + result.errorMessage);
            
            // Nếu xóa thành công, cập nhật lại danh sách
            if (result.isDeleted) {
                SwingUtilities.invokeLater(() -> refreshList());
            }
            
        } catch (ClassNotFoundException | SQLException e) {
            lblStatus.setText("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            lblStatus.setText("Lỗi: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Mở form lọc hóa đơn theo tháng với tháng và năm cụ thể
     * @param month Tháng
     * @param year Năm
     */
    private void openMonthFilterForm(int month, int year) {
        try {
            // Validate input
            if (month < 1 || month > 12) {
                JOptionPane.showMessageDialog(this, 
                    "Tháng phải nằm trong khoảng từ 1 đến 12!", 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (year < 1900 || year > 2100) {
                JOptionPane.showMessageDialog(this, 
                    "Năm không hợp lệ!", 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Tạo DAO
            MySQLElectricityBillMonthFilterDAO dao = new MySQLElectricityBillMonthFilterDAO();
            
            // Tạo Use Case
            ElectricityBillMonthFilterUseCase useCase = new ElectricityBillMonthFilterUseCase(dao);
            
            // Tạo View Model
            ElectricityBillMonthFilterViewModel monthViewModel = new ElectricityBillMonthFilterViewModel();
            
            // Tạo Controller
            ElectricityBillMonthFilterController controller = 
                new ElectricityBillMonthFilterController(useCase, monthViewModel);
            
            // Tạo View
            ElectricityBillMonthFilterView view = new ElectricityBillMonthFilterView(this);
            view.setViewModel(monthViewModel);
            view.setController(controller);
            
            // Set giá trị theo tham số
            view.setInitialValues(month, year);
            
            // Tự động thực hiện lọc
            controller.execute(month, year);
            
            // Hiển thị form
            view.setVisible(true);
            
            lblStatus.setText("Đã mở form lọc hóa đơn tháng " + month + "/" + year);
            
        } catch (ClassNotFoundException | SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            lblStatus.setText("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            lblStatus.setText("Lỗi: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Mở form tính trung bình thành tiền khách hàng nước ngoài
     */
    private void openForeignCustomerAverageCalculation() {
        try {
            // Tạo UseCase sử dụng Factory
            ForeignCustomerAverageCalculationUseCase averageUseCase = 
                ForeignCustomerAverageFactory.createUseCase();
            
            // Tạo ViewModel
            ForeignCustomerAverageViewModel averageViewModel = new ForeignCustomerAverageViewModel();
            
            // Tạo Controller
            ForeignCustomerAverageViewController averageController = 
                new ForeignCustomerAverageViewController(averageViewModel, averageUseCase);
            
            // Tạo View
            ForeignCustomerAverageView averageView = new ForeignCustomerAverageView(this);
            averageView.setViewModel(averageViewModel);
            averageView.setController(averageController);
            
            // Thực hiện tính toán và hiển thị
            averageView.executeCalculation();
            averageView.setVisible(true);
            
            lblStatus.setText("Đã tính trung bình thành tiền khách hàng nước ngoài");
            
        } catch (ClassNotFoundException | SQLException e) {
            lblStatus.setText("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            lblStatus.setText("Lỗi: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Mở form tổng số lượng từng loại khách hàng
     */
    private void openCustomerSummary() {
        try {
            // Tạo UseCase sử dụng Factory
            CustomerSummaryUseCase summaryUseCase = CustomerSummaryFactory.createUseCase();
            
            // Tạo ViewModel
            CustomerSummaryViewModel summaryViewModel = new CustomerSummaryViewModel();
            
            // Tạo Controller
            CustomerSummaryViewController summaryController = 
                new CustomerSummaryViewController(summaryViewModel, summaryUseCase);
            
            // Tạo View
            CustomerSummaryView summaryView = new CustomerSummaryView(this);
            summaryView.setViewModel(summaryViewModel);
            summaryView.setController(summaryController);
            
            // Thực hiện tính toán và hiển thị
            summaryView.executeCalculation();
            summaryView.setVisible(true);
            
            lblStatus.setText("Đã tính tổng số lượng từng loại khách hàng");
            
        } catch (ClassNotFoundException | SQLException e) {
            lblStatus.setText("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            lblStatus.setText("Lỗi: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Tìm kiếm trực tiếp từ thanh tìm kiếm chính
     */
    private void performDirectSearch() {
        String keyword = txtSearch.getText().trim();
        
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng nhập từ khóa để tìm kiếm!", 
                "Thông báo", JOptionPane.WARNING_MESSAGE);
            txtSearch.requestFocus();
            return;
        }
        
        try {
            // Tạo UseCase sử dụng Factory
            SearchElectricityBillUseCase searchUseCase = SearchElectricityBillFactory.createUseCase();
            
            // Tạo ViewModel
            SearchElectricityBillViewModel searchViewModel = new SearchElectricityBillViewModel();
            
            // Tạo Controller
            SearchElectricityBillViewController searchController = 
                new SearchElectricityBillViewController(searchViewModel, searchUseCase);
            
            // Tạo View
            SearchElectricityBillView searchView = new SearchElectricityBillView(this);
            searchView.setViewModel(searchViewModel);
            searchView.setController(searchController);
            searchView.setInitialKeyword(keyword);
            
            // Thực hiện tìm kiếm và hiển thị
            searchController.execute(keyword);
            searchView.setVisible(true);
            
            lblStatus.setText("Đang tìm kiếm với từ khóa: \"" + keyword + "\"");
            
        } catch (ClassNotFoundException | SQLException e) {
            lblStatus.setText("Lỗi kết nối cơ sở dữ liệu: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi kết nối cơ sở dữ liệu: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            lblStatus.setText("Lỗi: " + e.getMessage());
            JOptionPane.showMessageDialog(this, 
                "Lỗi: " + e.getMessage(), 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Refresh the bill list
     */
    private void refreshList() {
        if (viewModel != null) {
            try {
                MySQLElectricityBillListViewDAO listViewDAO = new MySQLElectricityBillListViewDAO();
                ElectricityBillListViewUseCase listViewUseCase = new ElectricityBillListViewUseCase(listViewDAO);
                ElectricityBillListViewController listViewController = 
                    new ElectricityBillListViewController(viewModel, listViewUseCase);
                listViewController.execute();
            } catch (Exception e) {
                lblStatus.setText("Lỗi khi tải lại danh sách: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Main method để chạy ứng dụng
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MainMenuUI().setVisible(true);
        });
    }
}