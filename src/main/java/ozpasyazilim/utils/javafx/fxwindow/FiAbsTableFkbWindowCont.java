package ozpasyazilim.utils.javafx.fxwindow;

import javafx.collections.transformation.FilteredList;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import ozpasyazilim.utils.fiCores.FiCollection;
import ozpasyazilim.utils.fiCores.FiReflection;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.javafx.gui.fxcomponents.*;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Fi(Util sınıfında olduğunu gösterir)
 * <p>
 * pullTable metodları implemente edilmesi gerektiği için Abstract yapıldı
 *
 * @param
 */
public abstract class FiAbsTableFkbWindowCont extends FxWindowCont {

  private String txSelected;
  private List<Fkb> listFkbSelected;
  private List<Fkb> listFkbAll;
  private Fkb fkbSelected;
  private Fkb fkbLastSaved;

  /**
   * Seçim Düğmesi
   */
  protected FxButton btnCrudSelect;

  /**
   * Rapor oluştur Düğmesi
   */
  protected FxButton btnCrudReport;
  protected FxButton btnCrudRefresh;

  private FxTableMigV2<Fkb> fxTableMig;

  public FiAbsTableFkbWindowCont() {
    super();
    setModuleLabel("FiTableWindow");
    //super.moduleCode =
  }

  @Override
  public void initCont() {
    super.initCont();

    fxTableMig = new FxTableMigV2<>();
    getModView().getMigContent().addGrowPushSpan(fxTableMig);

    //Loghelper.getInstance(getClass()).debug("MotTableWindowCont Init - View will init");
    //modView = new AbsMotTableWindowView(true);
  }

  /**
   * eğer thread ile çekilecekse data, thread içinde pullTableDataThread metodu çalıştırılır
   */
  abstract protected void pullTableData();

  /**
   * Thread için çalıştırılacak metod
   */
  abstract protected void pullTableDataThread();

  public Fkb getSelectedItemInTable() {
    return (Fkb) getFxTableView().getSelectedItemFi();
  }

  public <EntClazz, B> void assignBoSecim(FxTextFieldBtn fxTextFieldBtn, Function<EntClazz, B> fnKeyValue) {

    if (fxTextFieldBtn.getObjValue() == null) return;

    List<EntClazz> listData = (List<EntClazz>) fxTextFieldBtn.getObjValue();

    FilteredList<EntClazz> itemsCurrent = (FilteredList<EntClazz>) getFxTableView().getItemsSourceCurrentFi();
    Map<B, EntClazz> mapKeyToObject = FiCollection.listToMapSingle(listData, fnKeyValue);

    itemsCurrent.forEach(entity -> {
      B keyValue = fnKeyValue.apply(entity);
      if (mapKeyToObject.containsKey(keyValue)) {
        FiReflection.setter(entity, "boSecim", true);
        //entity.setBoSecim(true);
      }
    });
  }

  // Getters Setters

  public List<Fkb> getListFkbAll() {
    return listFkbAll;
  }

  public void setListFkbAll(List<Fkb> listFkbAll) {
    this.listFkbAll = listFkbAll;
  }

  public Fkb getFkbLastSaved() {
    return fkbLastSaved;
  }

  public void setFkbLastSaved(Fkb fkbLastSaved) {
    this.fkbLastSaved = fkbLastSaved;
  }

  public FxTableViewV2<Fkb> getFxTableView() {
    //return getModView().getFxTableMig().getFxTableView();
    return getFxTableMig().getFxTableView();
  }

  public String getTxSelected() {
    return txSelected;
  }

  public void setTxSelected(String txSelected) {
    this.txSelected = txSelected;
  }

  public List<Fkb> getListFkbSelected() {
    return listFkbSelected;
  }

  public void setListFkbSelected(List<Fkb> listFkbSelected) {
    this.listFkbSelected = listFkbSelected;
  }

  public FxMigPane getMigToolbar() {
    return getModView().getMigToolbar();
  }

  protected FxButton addBtnMotReport() {
    btnCrudReport = FxIcons.genBtnReport();
    getModView().getMigToolbar().add(btnCrudReport);
    return btnCrudReport;
  }

  protected void addBtnReportWithActionThread() {
    btnCrudReport = FxIcons.genBtnReport();
    getModView().getMigToolbar().add(btnCrudReport);
    btnCrudReport.setOnActionWithThread(this::pullTableData);
  }

  protected void addBtnReportWithAction() {
    btnCrudReport = FxIcons.genBtnReport();
    getModView().getMigToolbar().add(btnCrudReport);
    btnCrudReport.setOnAction((event) -> pullTableData());
  }

  public void registerDeleteOnTable(FxButton btn) {
    getFxTableView().addEventHandler(KeyEvent.KEY_RELEASED, event -> {
      if (event.getCode() == KeyCode.DELETE) {
        btn.fire();
      }
    });
  }

  public FxButton getBtnCrudReport() {
    return btnCrudReport;
  }

  public FxTableMigV2<Fkb> getFxTableMig() {
    return fxTableMig;
  }

  public void setFxTableMig(FxTableMigV2<Fkb> fxTableMig) {
    this.fxTableMig = fxTableMig;
  }

  public Fkb getFkbSelected() {
    return fkbSelected;
  }

  public void setFkbSelected(Fkb fkbSelected) {
    this.fkbSelected = fkbSelected;
  }

  public void actCrudRefresh() {
    pullTableData();
  }

  protected void addSelectAndRefreshButton() {
    btnCrudSelect = FxIcons.genBtnSecim();
    btnCrudRefresh = FxIcons.genBtnRefresh();
    // Add Layout
    getModView().getMigToolbar().add(btnCrudSelect);
    getModView().getMigToolbar().add(btnCrudRefresh);
  }

  protected void addRefreshButton() {
    btnCrudRefresh = FxIcons.genBtnRefresh();
    getModView().getMigToolbar().add(btnCrudRefresh);
  }

  protected void actBtnRefreshFire() {
    getBtnCrudRefresh().fire();
  }

  public FxButton getBtnCrudRefresh() {
    return btnCrudRefresh;
  }

}
