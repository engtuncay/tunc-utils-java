package ozpasyazilim.utils.javafx.fxwindow;

import javafx.scene.Node;
import ozpasyazilim.utils.fiCores.FiBool;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxDialogShow;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigHp;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigPaneView;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FiFxWindow;
import ozpasyazilim.utils.javafx.mvc.AbsFiModBaseCont;
import ozpasyazilim.utils.javafx.mvc.IFxTableSelectionCont;

public class FxSimpleContGen<E> extends AbsFiModBaseCont implements IFxTableSelectionCont<E> {

	FxMigPaneView modView;
	// Entity neden gerek duyuldu ???
	E entitySelected;

	public FxSimpleContGen() {

	}

	public FxSimpleContGen(Boolean withInit) {
		if (FiBool.isTrue(withInit)) {
			initCont();
		}
	}

	@Override
	public void initCont() {
		modView = new FxMigPaneView(FxMigHp.bui().lcgInset3Gap33().lcgNoGrid().getLcg());
	}


	@Override
	public FxMigPaneView getModView() {
		return modView;
	}

	public void openAsDialogSync(Node nodeRelative, Boolean boNonModal) {
		openAsDialogSync(nodeRelative,boNonModal,null, null);
	}

	/**
	 * Farklı Thread içinde yapılıyorsa platform runlater içinde kullanılmalı
	 */
	public void openAsDialogSync(Node nodeRelative, Boolean boNonModal, Integer width, Integer height) {
		FxDialogShow fxDialogShow = new FxDialogShow();

		if (getModView() == null) {
			initCont();
		}

		getModView().getRootPane().getStylesheets().add("app.css");
		FiFxWindow.creNodeWindow(nodeRelative, this, width, height, boNonModal);
	}

	@Override
	public E getCrudEntitySelected() {
		return entitySelected;
	}

	@Override
	public void setCrudEntitySelected(E crudEntitySelected) {
		this.entitySelected = crudEntitySelected;
	}


}
