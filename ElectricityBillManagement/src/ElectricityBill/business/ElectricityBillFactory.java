package ElectricityBill.business;

import ElectricityBill.persistence.ElectricityBillDTO;

public class ElectricityBillFactory {
    public static ElectricityBill createBill(ElectricityBillDTO dto) {
        if ("VIETNAMESE".equalsIgnoreCase(dto.customerType)) {
            return new VietNamCustomerElectricityBill(
                dto.id, 
                dto.customerName, 
                dto.billDate,
                dto.quantityKW != null ? dto.quantityKW : 0,
                dto.unitPrice != null ? dto.unitPrice : 0,
                dto.customerCategory != null ? dto.customerCategory : "",
                dto.quota != null ? dto.quota : 0
            );
        } else if ("FOREIGN".equalsIgnoreCase(dto.customerType)) {
            return new ForeignCustomerElectricityBill(
                dto.id, 
                dto.customerName, 
                dto.billDate,
                dto.quantityKW != null ? dto.quantityKW : 0,
                dto.unitPrice != null ? dto.unitPrice : 0,
                dto.nationality != null ? dto.nationality : ""
            );
        }
        
        return null;
    }
}