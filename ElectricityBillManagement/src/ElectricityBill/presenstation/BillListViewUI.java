package ElectricityBill.presenstation;

import java.awt.BorderLayout;
import java.text.SimpleDateFormat;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * BillListViewUI - Component chỉ chứa bảng danh sách hóa đơn
 * Được sử dụng như một component trong MainUI
 */
public class BillListViewUI extends JPanel implements Subscriber {
    private JTable table;
    private DefaultTableModel tableModel;
    private SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
    private ElectricityBillViewModel viewModel;
    
    public BillListViewUI() {
        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        // Table setup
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
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        add(new JScrollPane(table), BorderLayout.CENTER);
    }
    
    /**
     * Set ViewModel để nhận dữ liệu
     */
    public void setViewModel(ElectricityBillViewModel viewModel) {
        this.viewModel = viewModel;
        if (this.viewModel != null) {
            this.viewModel.registerSubscriber(this);
        }
    }
    
    /**
     * Hiển thị danh sách hóa đơn trong bảng
     */
    private void showList(ElectricityBillViewModel viewModel) {
        tableModel.setRowCount(0);
        for (ElectricityBillViewItem item : viewModel.listItem) {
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
    
    /**
     * Lấy ID hóa đơn được chọn
     * @return ID hóa đơn hoặc null nếu không có dòng nào được chọn
     */
    public String getSelectedBillId() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }
        return (String) tableModel.getValueAt(selectedRow, 1); // Cột 1 là "Mã HĐ"
    }
    
    /**
     * Lấy thông tin hóa đơn được chọn dưới dạng ElectricityBillViewItem
     * @return ElectricityBillViewItem hoặc null nếu không có dòng nào được chọn
     */
    public ElectricityBillViewItem getSelectedBillItem() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1 || viewModel == null || viewModel.listItem.isEmpty()) {
            return null;
        }
        
        // Tìm item tương ứng với dòng được chọn
        String selectedId = (String) tableModel.getValueAt(selectedRow, 1);
        for (ElectricityBillViewItem item : viewModel.listItem) {
            if (item.id.equals(selectedId)) {
                return item;
            }
        }
        return null;
    }
    
    /**
     * Lấy số dòng được chọn
     * @return Chỉ số dòng được chọn hoặc -1 nếu không có dòng nào được chọn
     */
    public int getSelectedRow() {
        return table.getSelectedRow();
    }
    
    /**
     * Chọn dòng theo chỉ số
     * @param rowIndex Chỉ số dòng cần chọn
     */
    public void setSelectedRow(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < table.getRowCount()) {
            table.setRowSelectionInterval(rowIndex, rowIndex);
        }
    }
    
    /**
     * Xóa selection
     */
    public void clearSelection() {
        table.clearSelection();
    }
    
    /**
     * Lấy số lượng dòng trong bảng
     * @return Số lượng dòng
     */
    public int getRowCount() {
        return tableModel.getRowCount();
    }
    
    /**
     * Lấy giá trị tại ô cụ thể
     * @param row Chỉ số dòng
     * @param column Chỉ số cột
     * @return Giá trị tại ô
     */
    public Object getValueAt(int row, int column) {
        return tableModel.getValueAt(row, column);
    }
    
    /**
     * Lấy reference đến JTable để có thể thêm listener từ bên ngoài
     * @return JTable instance
     */
    public JTable getTable() {
        return table;
    }
    
    /**
     * Lấy reference đến TableModel
     * @return DefaultTableModel instance
     */
    public DefaultTableModel getTableModel() {
        return tableModel;
    }
    
    /**
     * Cập nhật dữ liệu bảng khi ViewModel thay đổi
     */
    @Override
    public void update() {
        SwingUtilities.invokeLater(() -> {
            if (viewModel != null) {
                showList(viewModel);
            }
        });
    }
    
    /**
     * Làm sạch dữ liệu bảng
     */
    public void clearTable() {
        tableModel.setRowCount(0);
    }
    
    /**
     * Refresh dữ liệu bảng
     */
    public void refreshData() {
        if (viewModel != null) {
            showList(viewModel);
        }
    }
}