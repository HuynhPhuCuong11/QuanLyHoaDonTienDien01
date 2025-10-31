package ElectricityBill.business;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.persistence.ElectricityBillDTO;
import ElectricityBill.persistence.ElectricityBillListViewDAOGateway;

public class ElectricityBillListViewUseCase {
    ElectricityBillListViewDAOGateway viewDaoGateway;

    public ElectricityBillListViewUseCase(ElectricityBillListViewDAOGateway viewDaoGateway) {
        this.viewDaoGateway = viewDaoGateway;
    }
    
    public List<ElectricityBillViewDTO> execute(){
        List<ElectricityBill> list = null;
        List<ElectricityBillDTO> listDTO = null;
        listDTO = viewDaoGateway.getAll();
        list = this.convertToBusinessObjects(listDTO);
        return this.convertToViewDTO(list);
    }
    
    private List<ElectricityBill> convertToBusinessObjects(List<ElectricityBillDTO> dtos){
        List<ElectricityBill> electricityBills = new ArrayList<>();
        for (ElectricityBillDTO dto : dtos) {
            ElectricityBill electricityBill = ElectricityBillFactory.createBill(dto);
            if(electricityBill != null) {
                electricityBills.add(electricityBill);
            }
        }
        return electricityBills;
    }
    
    private List<ElectricityBillViewDTO> convertToViewDTO(List<ElectricityBill> bills) {
        List<ElectricityBillViewDTO> viewDTOs = new ArrayList<>();
        
        for (ElectricityBill bill : bills) {
            ElectricityBillViewDTO dto = new ElectricityBillViewDTO();
            dto.id = bill.getId();
            dto.customerName = bill.getCustomerName();
            dto.billDate = bill.getBillDate();
            dto.quantityKW = bill.getQuantity();
            dto.unitPrice = bill.getUnitPrice();
            dto.totalAmount = bill.calculateTotalAmount();
            
            if (bill instanceof VietNamCustomerElectricityBill) {
                VietNamCustomerElectricityBill vnBill = (VietNamCustomerElectricityBill) bill;
                dto.customerType = "Việt Nam";
                dto.customerCategory = vnBill.getCustomerCategoryDisplayName();
                dto.quota = vnBill.getQuota();
            } else if (bill instanceof ForeignCustomerElectricityBill) {
                ForeignCustomerElectricityBill fgBill = (ForeignCustomerElectricityBill) bill;
                dto.customerType = "Nước ngoài";
                dto.nationality = fgBill.getNationality();
            }
            
            viewDTOs.add(dto);
        }
        
        return viewDTOs;
    }
}