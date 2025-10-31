package ElectricityBill.presenstation;

import ElectricityBill.business.MainMenuUseCase;

public class MainMenuController {
	private MainMenuUseCase useCase;

    public MainMenuController(MainMenuUseCase useCase) {
        this.useCase = useCase;
    }

    public void handleMenuSelection(String option) {
        useCase.handleMenuSelection(option);
    }
}
