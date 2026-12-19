package ozpasyazilim.utils.javafx.fxwindow;

import javafx.scene.layout.Pane;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigHp;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxMigPane;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxTableMigV2;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxTableViewV2;
import ozpasyazilim.utils.javafx.mvc.IFiModViewEnt;
import ozpasyazilim.utils.javafx.mvc.IFiModView;

public class FxSimpleTableWindowView<EntClazz> implements IFiModViewEnt, IFiModView {

	// Containers
	// rootMigPane super de
	// private FxStackPane fxStackPane;
	private FxMigPane fxMigPane;
	private FxTableMigV2<EntClazz> fxTableMig;
	private FxMigPane fxMigToolbar;
	private FxMigPane fxMigHeader;
	private FxMigPane fxMigContent;

	public FxSimpleTableWindowView() {

	}

	public FxSimpleTableWindowView(Boolean withInit) {
		initGui();
	}

	@Override
	public void initGui() {
		// Container Initial.
		this.fxMigPane = new FxMigPane(FxMigHp.bui().lcgInset3Gap33().getLcgPrepOnly());
//		setRootMigPane(fxMigPane);

		fxMigHeader = new FxMigPane(FxMigHp.bui().lcgInset0Gap00().getLcgPrepOnly());

		// Comp Init
		fxTableMig = new FxTableMigV2<>();
		fxMigToolbar = new FxMigPane(FxMigHp.bui().lcgInset3Gap33().lcgNoGrid().getLcg()); // lcStandard2WithInset3
		fxMigContent = new FxMigPane(FxMigHp.getLcgStd2Inset0Gap50());

		this.fxMigContent.add(fxTableMig, "span,grow,push");

		// Container Setup
		this.fxMigPane.add(fxMigToolbar, "span,growx,pushx");
		this.fxMigPane.add(fxMigHeader, "span,growx,pushx");
		this.fxMigPane.add(fxMigContent, "span,grow,push");

		//fxTableMig.setPrefWidth(prefWidth);

//		forEach(o -> {
//			TableColumn tc = (TableColumn) o;
//			tc.getPreferredWidth();
//		});


	}

	@Override
	public Pane getRootPane() {
		return fxMigPane;
	}

	public FxMigPane getFxMigToolbar() {
		return fxMigToolbar;
	}

	public FxTableMigV2<EntClazz> getFxTableMig() {
		return fxTableMig;
	}

	public FxTableViewV2<EntClazz> getFxTableView() {
		return getFxTableMig().getFxTableView();
	}

	public FxMigPane getFxMigPane() {
		return fxMigPane;
	}

	public FxMigPane getFxMigContent() {
		return fxMigContent;
	}

	public FxMigPane getFxMigHeader() {return fxMigHeader;}
}
