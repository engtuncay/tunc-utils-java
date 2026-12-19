package ozpasyazilim.utils.javafx.gui.fxcomponents;

import ozpasyazilim.utils.fiDbOrm.OzColType;

public class FxTextFieldBtnWitLblV2<EntClazz> extends FxTextFieldBtn<EntClazz> implements IFiNode {

	OzColType compValueType;

	public FxTextFieldBtnWitLblV2() {
		setup(null);
	}

	public FxTextFieldBtnWitLblV2(Long lnDurationChange){
		setup(lnDurationChange);
	}

	public void setup(Long lnDurationChange) {
		addLabelBelowRow();
		activateChangeEvent(lnDurationChange);
	}

	@Override
	public void setCompValueType(OzColType compValueType) {
		this.compValueType = compValueType;
	}

	@Override
	public Object getCompValueByColType() {
		return null;
	}

//	public FxLabel getLblAciklama() {return lblAciklama;}
//
//	public Consumer<String> getFnLblDataChange() {
//		return fnLblDataChange;
//	}

//	public void setFnLblDataChange(Consumer<String> fnLblDataChange) {
//		this.fnLblDataChange = fnLblDataChange;
//	}

//	public Long getLnDurationChangeDefaultVal() {
//		if (lnDurationChange == null) {
//			return 500l;
//		}
//		return lnDurationChange;
//	}

//	public void setLnDurationChange(Long lnDurationChange) {
//		this.lnDurationChange = lnDurationChange;
//	}

//	public void setLblText(String txValue) {
//		getLblAciklama().setText(txValue);
//	}

}
