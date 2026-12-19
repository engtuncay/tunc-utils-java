package ozpasyazilim.utils.javafx.gui.fxcomponents;

import javafx.collections.ObservableList;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import ozpasyazilim.utils.fiAnnotations.FiDraft;
import ozpasyazilim.utils.fiCores.FiBool;
import ozpasyazilim.utils.fiCores.FiString;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiContainers.FkbList;
import ozpasyazilim.utils.javafx.gui.components.ComboItemText;
import ozpasyazilim.utils.fiLogs.Loghelper;
import ozpasyazilim.utils.fiDbOrm.FiCol;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class FxComboBoxSimple extends FxComboBox<ComboItemText> {

	public FxComboBoxSimple() {
		super();
	}

	public FxComboBoxSimple(Boolean isEnabledListenValue) {
		super();
		enableListenValue(isEnabledListenValue);
	}

	public void enableListenValue(Boolean isEnabledListenValue) {
		if(FiBool.isTrue(isEnabledListenValue)){
			getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> setTxValue(newValue.getValue()));
		}
	}


	public FxComboBoxSimple(String prompText) {
		super();
		setPromptText(prompText);
	}

	public FxComboBoxSimple(ObservableList<ComboItemText> items) {
		super(items);
	}

	public void addFiItems(List<String> list) {
		for (String s : list) {
			getItems().add(new ComboItemText(s, s));
		}
	}

	public void activateSelectedItem() {

		if (FiString.isEmpty(getTxValue())) {
			getSelectionModel().select(0);
		} else {
			setSelectedItemByTxValueFi();
		}

	}

	public void setSelectedItemByTxValueFi() {

		if (FiString.isEmpty(getTxValue()) || isEmptyComboBox()) return;

		ObservableList<ComboItemText> items = getItems();

		for (int index = 0; index < items.size(); index++) {

			ComboItemText item = items.get(index);
			if (item.getValue() == null) continue;

			if (item.getValue().equals(getTxValue())) {
				// Thread içinde çalıştırılırsa, thread bittikten sonra seçim gerçekleşir.
				setSelectedItemFiAsync(index);
				break;
			}

		}
	}

	public void addComboItem(ComboItemText item) {
        super.addComboItem(item);
    }

	public void addSecureComboItem(ComboItemText comboItem, Predicate<String> predSecureCheck) {
		if(predSecureCheck.test(comboItem.getTxCode())){
			getItems().add(comboItem);
		}
	}

	public <PrmEnt> void addFiList(List<PrmEnt> list, Function<PrmEnt, Object> fnValue, Function<PrmEnt, Object> fnLabel) {

		for (PrmEnt prmEnt : list) {
			getItems().add(ComboItemText.buiLabelValue(fnLabel.apply(prmEnt), fnValue.apply(prmEnt)));
		}

	}

	public void addFkbList(FkbList list, FiCol fnValue, FiCol fnLabel) {

		for (Fkb fkb : list) {
			getItems().add(ComboItemText.buiLabelValue(fkb.getFicVal(fnLabel), fkb.getFicVal(fnValue)));
		}

	}

	public void addFirstItemAsNull() {
		addComboItem(new ComboItemText("Seçiniz", null));
	}

	public void addComboItem(String value, String label) {
		addComboItem(new ComboItemText(label, value));
	}

	public void addComboItemObjFi(Object value, String label) {
		addComboItem(value.toString(),label);
	}

	@FiDraft
	public void addEnterListenerFi() {
		// selection alternatif yöntemi bulunamadı
		setOnKeyPressed(e -> {
			if (e.getCode() == KeyCode.ENTER) {
				ComboItemText selectedItem = getSelectionModel().getSelectedItem();
				Loghelper.get(getClass()).debug("Entered"+selectedItem.getValue());
			}
		});

		addEventHandler(KeyEvent.KEY_PRESSED,event -> {
			ComboItemText selectedItem = getSelectionModel().getSelectedItem();
			Loghelper.get(getClass()).debug("keypressed"+selectedItem.getValue());
		});

		setOnMouseEntered(event -> {
			ComboItemText selectedItem = getSelectionModel().getSelectedItem();
			Loghelper.get(getClass()).debug("Mouse entered:"+selectedItem.getValue());
		});
	}


	public ComboItemText getSelectedItemFiNtn() {
		if (getSelectedItemFi()==null) {
			return new ComboItemText("","");
		}

		return super.getSelectedItemFi();
	}
}
