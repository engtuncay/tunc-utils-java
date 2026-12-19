package ozpasyazilim.utils.javafx.mvc;

/**
 * FxTableView2'de selectAndClose metodu için yapıldı.
 *
 * @param <EntClazz>
 */
public interface IFxTableSelectionCont<EntClazz> extends IFiModCont {

	// entitySelected
	EntClazz getCrudEntitySelected();

	void setCrudEntitySelected(EntClazz crudEntitySelected);


}

