package ozpasyazilim.utils.fiCores;

import ozpasyazilim.utils.javafx.gui.fxcomponents.FxDialogShow;
import ozpasyazilim.utils.fiContainers.Fdr;

public class FiResult {


	public void consoleResult(Boolean result){

		if(result){
			System.out.println("İşlem Başarıyla Gerçekleşti.");
		}else{
			System.out.println("Hata Oluştu.");
		}

	}


	public void popFiDbResult(Fdr fdr) {

		if(fdr.getFdBoResult()){
			FxDialogShow.showPopWarn("*** İşlem Başarıyla Gerçekleşti ***");
		}else{
			FxDialogShow.showPopWarn("!!! Hata Oluştu.!!!");

			if(fdr.getFdException()!=null){
				FxDialogShow.showModalWarningAlert("Hata Detayı:\n"+ fdr.getFdException().getMessage());
			}

		}


	}
}
