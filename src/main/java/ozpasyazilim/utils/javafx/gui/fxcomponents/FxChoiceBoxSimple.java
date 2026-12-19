package ozpasyazilim.utils.javafx.gui.fxcomponents;

import javafx.collections.ObservableList;
import ozpasyazilim.utils.javafx.gui.components.ComboItemText;

public class FxChoiceBoxSimple extends FxChoiceBox<ComboItemText> {

	public FxChoiceBoxSimple() {
	}

	public FxChoiceBoxSimple(ObservableList<ComboItemText> items) {
		super(items);
	}


	public ComboItemText getFiSelectedItem() {
		return selectionModelProperty().get().getSelectedItem();
	}


}
