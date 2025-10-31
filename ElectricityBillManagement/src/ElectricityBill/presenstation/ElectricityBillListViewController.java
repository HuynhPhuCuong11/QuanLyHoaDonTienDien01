package ElectricityBill.presenstation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import ElectricityBill.business.ElectricityBillListViewUseCase;
import ElectricityBill.business.ElectricityBillViewDTO;

public class ElectricityBillListViewController {
	private ElectricityBillViewModel model;
	private ElectricityBillListViewUseCase listViewUseCase;
	
	public ElectricityBillListViewController(ElectricityBillViewModel model,
			ElectricityBillListViewUseCase listViewUseCase) {
		this.model = model;
		this.listViewUseCase = listViewUseCase;
	}
	
	public void execute() {
		List<ElectricityBillViewDTO> newList = listViewUseCase.execute();
		
		List<ElectricityBillViewItem> listPrensent = this.converToPresent(newList);
		
		model.listItem = listPrensent;
		
		model.notifySubscribers();
	}
	
	private List<ElectricityBillViewItem> converToPresent(List<ElectricityBillViewDTO> listDTO){
		List<ElectricityBillViewItem> list = new ArrayList<ElectricityBillViewItem>();
		SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy");
		
		int stt = 1;
		for (ElectricityBillViewDTO dto : listDTO) {
			ElectricityBillViewItem item = new ElectricityBillViewItem();
			item.stt = stt++;
			item.id = dto.id;
			item.customerName = dto.customerName;
			item.billDate = fmt.format(dto.billDate);
			item.customerType = dto.customerType;
			item.quantityKW = String.format("%.2f",dto.quantityKW);
			item.unitPrice = String.format("%.2f",dto.unitPrice);
			item.totalAmount = String.format("%.2f",dto.totalAmount);
			
			if ("Việt Nam".equals(dto.customerType)) {
                item.additionalInfo = dto.customerCategory + " (ĐM: " + String.format("%.0f", dto.quota) + ")";
            } else {
                item.additionalInfo = dto.nationality;
            }
			
			list.add(item);
		}
		return list;
	}
}
