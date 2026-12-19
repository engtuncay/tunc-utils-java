package ozpasyazilim.utils.javafx.fxwindow;

import javafx.scene.layout.Pane;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigHp;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigPane;
import ozpasyazilim.utils.javafx.mvc.IFiModViewEnt;
import ozpasyazilim.utils.javafx.mvc.IFiModView;

public class FxSimpleWindowView implements IFiModViewEnt, IFiModView {

	// Containers
	// rootMigPane super de
	// private FxStackPane fxStackPane;
	private FxMigPane migRoot;
	private FxMigPane migToolbar;
	private FxMigPane migContent;
	private FxMigPane migFooter;

	public FxSimpleWindowView() {

	}

	public FxSimpleWindowView(Boolean withInit) {
		initGui();
	}

	@Override
	public void initGui() {
		// Root Container
		this.migRoot = new FxMigPane(FxMigHp.bui().lcgInset3Gap33().getLcgPrepOnly());
		//setRootMigPane(fxMigPane);

		migToolbar = new FxMigPane(FxMigHp.bui().lcgInset3Gap33().lcgNoGrid().getLcg()); // lcStandard2WithInset3
		migContent = new FxMigPane(FxMigHp.getLcgStd2Inset0Gap50());
		migFooter = new FxMigPane(FxMigHp.bui().lcgInset0Gap00().getLcgPrepOnly());

		// Container Setup
		this.migRoot.add(migToolbar, "span,growx,pushx");
		this.migRoot.add(migContent, "span,grow,push");
		this.migRoot.add(migFooter, "span,growx,pushx");
		//fxTableMig.setPrefWidth(prefWidth);
	}

	@Override
	public Pane getRootPane() {
		return migRoot;
	}

	public FxMigPane getMigToolbar() {
		return migToolbar;
	}

	public FxMigPane getMigRoot() {
		return migRoot;
	}

	public FxMigPane getMigContent() {
		return migContent;
	}

	public FxMigPane getMigFooter() {return migFooter;}
}
