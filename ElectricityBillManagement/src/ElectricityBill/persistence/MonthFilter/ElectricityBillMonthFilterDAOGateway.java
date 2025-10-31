package ElectricityBill.persistence.MonthFilter;

import java.util.List;

import ElectricityBill.persistence.ElectricityBillDTO;

public interface ElectricityBillMonthFilterDAOGateway {
    /**
     * Lấy danh sách hóa đơn theo tháng và năm
     * @param month Tháng (1-12)
     * @param year Năm
     * @return Danh sách hóa đơn trong tháng
     */
    List<ElectricityBillDTO> getBillsByMonth(int month, int year);
    
    /**
     * Đếm tổng số hóa đơn trong tháng
     * @param month Tháng (1-12)
     * @param year Năm
     * @return Số lượng hóa đơn
     */
    int getTotalBillsInMonth(int month, int year);
    
    /**
     * Tính tổng tiền của tất cả hóa đơn trong tháng
     * @param month Tháng (1-12)
     * @param year Năm
     * @return Tổng tiền
     */
    double getTotalAmountInMonth(int month, int year);
}