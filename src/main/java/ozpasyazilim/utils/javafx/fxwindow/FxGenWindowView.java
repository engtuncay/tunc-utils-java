package ozpasyazilim.utils.javafx.fxwindow;

import javafx.scene.layout.Pane;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxFormMigDep;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigHp;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigPane;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxTableMigV2;
import ozpasyazilim.utils.javafx.mvc.IFiModView;

public class FxGenWindowView implements IFiModView {

	// Containers
	private FxMigPane fxRootMigPane;
	private FxMigPane fxMigToolbar;
	private FxMigPane fxContent;

	private FxFormMigDep fxFormMig;
	private FxTableMigV2 fxTableMig;


	public FxGenWindowView() {

	}

	public FxGenWindowView(Boolean withInit) {
		initGui();
	}

	@Override
	public Pane getRootPane() {
		return fxRootMigPane;
	}

	@Override
	public void initGui() {

		// root init
		fxRootMigPane = new FxMigPane(FxMigHp.bui().lcgInset3Gap33().getLcgPrepOnly());

		// Container Initial.
		fxFormMig = new FxFormMigDep();
		fxMigToolbar = new FxMigPane(FxMigHp.bui().lcgInset3Gap33().getLcgPrepOnly());
		fxTableMig = new FxTableMigV2();
		fxContent = new FxMigPane(FxMigHp.bui().lcgInset0Gap50().getLcgPrepOnly());

		// Comp Init

		// hbox kullanılırsa
		//hbxToolbar = new HBox(10);
		//hbxToolbar.setAlignment(Pos.CENTER_RIGHT);

		// Container Setup
		fxContent.add(fxTableMig, "span,grow,push");
		getFxRootMigPane().add(fxMigToolbar, "span,growx,pushx");
		getFxRootMigPane().add(fxFormMig, "span,growx,pushx");
		getFxRootMigPane().add(fxContent, "span,grow,push");

	}

	public FxMigPane getFxRootMigPane() {
		return fxRootMigPane;
	}

	public FxFormMigDep getFxFormMig() {
		return fxFormMig;
	}

	public FxMigPane getFxMigToolbar() {
		return fxMigToolbar;
	}

	public FxTableMigV2 getFxTableMig() {
		return fxTableMig;
	}


}
