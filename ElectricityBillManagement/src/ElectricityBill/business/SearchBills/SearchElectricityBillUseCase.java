package ElectricityBill.business.SearchBills;

import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.ElectricityBill;
import ElectricityBill.business.ElectricityBillFactory;
import ElectricityBill.business.VietNamCustomerElectricityBill;
import ElectricityBill.business.ForeignCustomerElectricityBill;
import ElectricityBill.persistence.ElectricityBillDTO;
import ElectricityBill.persistence.SearchBills.SearchElectricityBillDAOGateway;
import ElectricityBill.persistence.SearchBills.SearchElectricityBillDTO;

public class SearchElectricityBillUseCase {
    private SearchElectricityBillDAOGateway daoGateway;
    
    public SearchElectricityBillUseCase(SearchElectricityBillDAOGateway daoGateway) {
        this.daoGateway = daoGateway;
    }
    
    public List<SearchElectricityBillViewDTO> execute(String keyword) {
        List<SearchElectricityBillDTO> dtoList = daoGateway.searchBills(keyword);
        List<ElectricityBill> businessObjects = this.convertToBusinessObjects(dtoList);
        
        return this.convertToViewDTO(businessObjects);
    }
    
    private List<ElectricityBill> convertToBusinessObjects(List<SearchElectricityBillDTO> dtos) {
        List<ElectricityBill> electricityBills = new ArrayList<>();
        for (SearchElectricityBillDTO dto : dtos) {
            // Convert SearchElectricityBillDTO to ElectricityBillDTO for factory
            ElectricityBillDTO factoryDto = new ElectricityBillDTO();
            factoryDto.id = dto.id;
            factoryDto.customerName = dto.customerName;
            factoryDto.billDate = dto.billDate;
            factoryDto.customerType = dto.customerType;
            factoryDto.quantityKW = dto.quantityKW;
            factoryDto.unitPrice = dto.unitPrice;
            factoryDto.totalAmount = dto.totalAmount;
            factoryDto.customerCategory = dto.customerCategory;
            factoryDto.quota = dto.quota;
            factoryDto.nationality = dto.nationality;
            
            ElectricityBill electricityBill = ElectricityBillFactory.createBill(factoryDto);
            if(electricityBill != null) {
                electricityBills.add(electricityBill);
            }
        }
        return electricityBills;
    }
    
    private List<SearchElectricityBillViewDTO> convertToViewDTO(List<ElectricityBill> bills) {
        List<SearchElectricityBillViewDTO> viewDTOs = new ArrayList<>();
        
        for (ElectricityBill bill : bills) {
            SearchElectricityBillViewDTO dto = new SearchElectricityBillViewDTO();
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