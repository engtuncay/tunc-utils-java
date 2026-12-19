package ozpasyazilim.utils.javafx.gui.fxcomponents;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.*;
import javafx.scene.text.TextAlignment;
import org.apache.commons.beanutils.PropertyUtils;
import org.tbee.javafx.scene.layout.MigPane;
import ozpasyazilim.utils.fiContainers.FiListString;
import ozpasyazilim.utils.fiFnInterface.TriConsumer;
import ozpasyazilim.utils.fiAnnotations.FiDraft;
import ozpasyazilim.utils.fiCores.*;
import ozpasyazilim.utils.fiContainers.Fkb;

import ozpasyazilim.utils.fimetas.FicFtQuery;
import ozpasyazilim.utils.javafx.gui.components.FxTableCellValueFactoryForFkb;
import ozpasyazilim.utils.javafx.gui.fxTableViewExtra.NestedPropertyValueFactory;
import ozpasyazilim.utils.fiLogs.Loghelper;
import ozpasyazilim.utils.fimetas.fimOther.FimFicTxFilterType;
import ozpasyazilim.utils.javafx.mvc.IFiCol;
import ozpasyazilim.utils.javafx.mvc.IFxTableCont;
import ozpasyazilim.utils.javafx.mvc.IFxTableSelectionCont;
import ozpasyazilim.utils.fiCores.FiReflection;
import ozpasyazilim.utils.fiContainers.FnResult;
import ozpasyazilim.utils.fiDbOrm.FicList;
import ozpasyazilim.utils.arsivx.table.OzColSummaryType;
import ozpasyazilim.utils.fiDbOrm.OzColType;
import ozpasyazilim.utils.fiDbOrm.FiCol;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * CellFactory : hücre üretim fabrikası TableColumn input alır, output olarak TableCell verir.
 * <p>
 * setupCellValueAndEditorFactory metodunda setup edilir.
 * <p>
 * Fkb için setupCellValueAndEditorFactoryAsFkb kullanılır
 * <p>
 * (Callback bir fonksiyondur.) Callback < TableColumn<S, T>, TableCell<S, T> >
 *
 * @param <EntClazz>
 */
public class FxTableViewV2<EntClazz> extends TableView<EntClazz> implements IFxComp {

  //private static final Logger log = LoggerFactory.getLogger(FxTableView2.class);
  private Class<EntClazz> entityClass;

  /**
   * Table Id
   */
  private String fxId;
  private Map<String, Object> styleMap;
  private List<FxTableCol2> listFxTableCol;
  private FilteredList<EntClazz> filteredList;

  private TriConsumer<TableRow,Boolean,Object> fnRowHighlight;

  /**
   * Tv:TableView LnId
   */
  private Integer tvLnId;

  private String tvTxId;

  // gereksiz çıkartılabilir
  private Boolean boFilteredListActive;

  /**
   * Dataların FiKeybean olarak yüklendiği durumu gösterir
   */
  private Boolean boFkbEnabled;

  // Filter Editor Lokal false olanlar hariç lokal filtreleme enable edilir (ve Remote çıkarıldı)
  private Boolean boEnableLocalFilterEditor;
  // Remote Filter enable edilir, filter comp de enter action enable yapılır
  private Boolean boEnableRemoteFilterEditor;
  private Boolean boEnableSummaryHeader;

  private List<Consumer<FiCol>> listenerBoSelection;

  // ****** Sayfalama Alanları

  /**
   * use fnPageChanged
   */
  @Deprecated
  private BiConsumer<Integer, Integer> fnPageAction;

  private Runnable fnPageChanged;

  // Sayfalama componentleri

  private FxButton btnPageBegin;
  private FxButton btnPagePrev;
  private FxButton btnPageForward;
  private FxButton btnPageEnd;

  // sayfadaki ilk satırın index no (1 den başlayarak)
  private Integer lnPageStartIndex;
  private Integer lnPageSize;
  private Integer lnTotalSize;

  private Integer lnCurrentPageNo;
  private FxLabel lblPageNoIndex;

  /**
   * Sayfalamanın aktif olduğunu gösterir
   */
  private Boolean boPagingInitialized;

  // --- end - Sayfalama

  private Runnable fnSummaryChanged;

  /**
   * Lokal içeriden yapılan filtrelemedir(ör.tablonun filter editorden gelen)
   */
  private Predicate predFilterLocal;

  /**
   * predFilterSpec1 - kullanıcı tarafından özel eklenen liste filtresi
   * <p>
   * Tüm filtreler, tabloya data eklenirken çalıştırılır.
   */
  private Predicate predFilterSpec1;

  /**
   * Diğer özel filtreler buraya eklenir
   */
  private List<Predicate> predFilterExtraList;


  private BooleanProperty propHeaderChange = new SimpleBooleanProperty(false);

  // Filter Node enter basılınca yapılacak işlem
  private EventHandler<KeyEvent> colRemoteFilterEnterEvent;
  // iç Mekanizmada wrapper sınıfı çalıştırılıyor (dıştan kullanılmıyor)
  private EventHandler<KeyEvent> colFilterNodeEnterEventWrapper;

  // filter node da aşağı tuşuna basınca elemanlar gider
  private EventHandler<KeyEvent> colFilterNodeKeyDownEvent;

  //private String headerSummaryClass = "tblHeaderSummary";

  // TableRow factory içerisine eklenecek eventlar bu map in içerisine tanımlanır
  private Map<FiFxTableRowActions, Consumer<TableRow>> mapTableRowEvents;

  private Map<FiFxTableRowActions, Consumer<EntClazz>> mapTableRowEventsByEntity;

  // Satır Actionları
  //EventHandler<MouseEvent>
  //BiConsumer<MouseEvent, TableRow> fiRowDoubleClickEvent;
  //TriConsumer<Object, Boolean, TableRow> fiRowFactoryUpdateFn;

  private Boolean boConfigAutoScrollToLast;

  // ctrl c basılınca key event için yapıldı , yerine addeventhandler eklendi
  //private ObjectProperty<KeyEvent> propTblKeyEvent = new SimpleObjectProperty<>();

  /**
   * FxTable comp'i , fxtableMig (parent reference) içerisinde ise buraya set edilir.
   */
  private FxTableMigV2 fxTableMig;

  /**
   * Header gelen fkb'ye ek olarak alanlar buraya eklenebilir.
   */
  private Fkb fkbHeaderFilterExtra;
  private FicList ficsFormElemsHeaderFilterExtra;

  IFxTableCont ifxTableCont;

  private FxButton btnExtraFilter;
  private Fkb fkbPaging;

  /**
   * Ek Filtreleme Kriterleri
   */
  private FicList ficListEkKriter;

  // ******* constructors

  public FxTableViewV2() {
    super();
    setupFxTableByConstructor();
  }

  // *********** Metodlar

  public void removeItemsAllFi() {
    setItemsAsFilteredList(new ArrayList());
  }

  public void setPagingButtonsDisable(boolean boDisabled) {
    if (getBtnPagePrev() != null) getBtnPagePrev().setDisable(boDisabled);
    if (getBtnPageBegin() != null) getBtnPageBegin().setDisable(boDisabled);
    if (getBtnPageForward() != null) getBtnPageForward().setDisable(boDisabled);
    if (getBtnPageEnd() != null) getBtnPageEnd().setDisable(boDisabled);
  }

  public void actiSelectionToSingleCell() {
    // set selection mode to only 1 row
    // getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
    getSelectionModel().setCellSelectionEnabled(true);
  }

  public Boolean existColumn(String fieldName) {
    for (FiCol fiTableCol : getFiColList()) {
      if (fiTableCol.getFcTxFieldName().equals(fieldName)) {
        return true;
      }
    }
    return false;
  }

  public Boolean removeSelectedItem() {
    EntClazz selectedItemFiGen = getSelectedItemFiGen();

    if (selectedItemFiGen == null) {
      return false;
    }
    removeItemFi(selectedItemFiGen);
    return true;
  }


  public void selectItemFi(int index) {
    getSelectionModel().select(index);
  }

  public void removeColsAllFi() {
    setListFxTableCol(null);
    getColumns().clear();
  }

  public void removeItemsByPredicate(Predicate<EntClazz> predicateToRemove) {

    List<EntClazz> listSilinecek = new ArrayList<>();

    for (EntClazz entity : getItemsSourceAllFi()) {
      if (predicateToRemove.test(entity)) {
        listSilinecek.add(entity);
      }
    }

    for (EntClazz entity : listSilinecek) {
      removeItemFi(entity);
    }

  }


  /**
   * Constructor ile başlangıçta setup edilecek şeyler
   */
  private void setupFxTableByConstructor() {
    setupCopySelectionToClipboard();
  }

  // ****** Static Methods

  public static void setFiColFilterableToTrueIfNull(List<FxTableCol2> colTblMain) {
    colTblMain.forEach(fxTableCol -> {
      if (fxTableCol.getRefFiCol().getBoFilterableLocal() == null) fxTableCol.getRefFiCol().setBoFilterableLocal(true);
    });
  }

  public static void setFiColFilterableToTrueIfNullForIFiCol(List<IFiCol> listFiCol) {
    listFiCol.forEach(ificol -> {
      if (ificol.getBoFilterableLocal() == null) ificol.setBoFilterableLocal(true);
    });
  }

  public FilteredList<EntClazz> getItemsCheckedByBoolField(String fieldnameForSelection) {

    return getItemsSourceCurrentFi(ent -> {

      if (ent instanceof Fkb) {
        Fkb fkbRow = (Fkb) ent;
        return FiBool.or(fkbRow.getAsBool(fieldnameForSelection), false);
      }

      try {
        return FiBool.convertBooleanElseFalse(PropertyUtils.getNestedProperty(ent, fieldnameForSelection));
      } catch (Exception e) {
        e.printStackTrace();
        return false;
      }
    });

  }

  public List<EntClazz> getItemsCheckedCurrentByBoolField(String fieldForSelection) {

    List<EntClazz> list = new ArrayList<>();

    FilteredList<EntClazz> itemsCurrentFi = getItemsSourceCurrentFi(ent -> {

      if (ent instanceof Fkb) {
        Fkb fkbRow = (Fkb) ent;
        return FiBool.or(fkbRow.getAsBool(fieldForSelection), false);
      }

      try {
        return FiBool.convertBooleanElseFalse(PropertyUtils.getNestedProperty(ent, fieldForSelection));
      } catch (Exception e) {
        Loghelper.get(getClass()).error(FiException.exTosMain(e));
        return false;
      }
    });

    list.addAll(itemsCurrentFi);

    return list;
  }

  public List<EntClazz> getItemsUnChecked() {
    return getItemsUnCheckedByBoolField(getSelectionColName());
  }

  public List<EntClazz> getItemsUnCheckedByBoolField(String fieldForSelection) {

    List<EntClazz> list = new ArrayList<>();

    FilteredList<EntClazz> itemsCurrentFi = getItemsSourceCurrentFi(ent -> {

      if (ent instanceof Fkb) {
        Fkb fkbRow = (Fkb) ent;
        return FiBool.or(fkbRow.getAsBool(fieldForSelection), false);
      }

      try {
        return FiBool.isFalseOrNull(FiBool.convertBoolean(PropertyUtils.getNestedProperty(ent, fieldForSelection)));
      } catch (Exception e) {
        Loghelper.get(getClass()).error(FiException.exTosMain(e));
        return false;
      }
    });

    list.addAll(itemsCurrentFi);

    return list;
  }



  public List<EntClazz> getItemsChecked() {
    return getItemsCheckedCurrentByBoolField(getSelectionColName());
  }

  /**
   * ItemsChecked By BoSelect (field) As List In Current Elements
   * <p>
   * Liste üzerinde çıkarmalar eklemeler tablo listesini eklememesi için yeni bir list için oluşturuldu
   *
   * @return
   */
  public List<EntClazz> getItemsCheckedCurrentFi() {
    return new ArrayList<>(getItemsSourceCheckedCurrentFi());
  }

  public List<EntClazz> getItemsCheckedCurrentWitWarn() {
    List<EntClazz> arrayList = new ArrayList<>(getItemsSourceCheckedCurrentFi());

    if (arrayList.isEmpty()) {
      Platform.runLater(() -> {
        FxDialogShow.showPopWarn("Lütfen tablodan seçim yapınız.");
      });
    }

    return arrayList;
  }

  /**
   * Sadece current listedeki seçilenleri verir
   *
   * @param boEnableWarn
   * @return
   */
  public List<EntClazz> getItemsCheckedOrSelItemAsList(Boolean boEnableWarn) {
    List<EntClazz> arrayList = new ArrayList<>(getItemsSourceCheckedCurrentFi());

    if (arrayList.isEmpty()) arrayList = getSelectedItemGenAsListFi();

    if (FiBool.isTrue(boEnableWarn) && arrayList.isEmpty()) {
      Platform.runLater(() -> {
        FxDialogShow.showPopWarn("Lütfen tablodan seçim yapınız.");
      });
    }

    return arrayList;
  }

  public List<EntClazz> getItemsSelectedAsList(Boolean boEnableWarn) {
    List<EntClazz> listSelected = getSelectedItemGenAsListFi();

    if (FiBool.isTrue(boEnableWarn) && listSelected.isEmpty()) {
      Platform.runLater(() -> {
        FxDialogShow.showPopWarn("Lütfen tablodan seçim yapınız.");
      });
    }

    return listSelected;
  }

  /**
   * SourceList içinde satır silinince  tomatik filtered list etkilenip
   * <p>
   * filt.list'den de çıkartılıyor,dinamik olarak.
   * <p>
   * Dikkatli kullanılmalı.
   *
   * @return
   */
  public FilteredList<EntClazz> getItemsSourceCheckedCurrentFi() {

    return getItemsSourceCurrentFi(ent -> {

      if (ent instanceof Fkb) {
        Fkb fkbRow = (Fkb) ent;
        return FiBool.or(fkbRow.getAsBool(getFiColSelection().getFcTxFieldName()), false);
      }

      try {
        return FiBool.convertBooleanElseFalse(PropertyUtils.getNestedProperty(ent, getFiColSelection().getFcTxFieldName()));
      } catch (Exception e) { // çevirmede hata olursa false döner
        Loghelper.get(getClass()).debug("bool çevirmede hata" + FiException.exToErrorLog(e));
        return false;
      }
    });

  }

  public FilteredList<EntClazz> getItemsSourceCheckedCurrentFkb() {

    return getItemsSourceCurrentFi(ent -> {

      if (ent instanceof Fkb) {
        Fkb fkbRow = (Fkb) ent;
        return FiBool.or(fkbRow.getAsBool(getFiColSelection().getFcTxFieldName()), false);
      }

      return false;
    });

  }

  public List<EntClazz> getItemsCheckedInAllElementsFi() {

    FilteredList<EntClazz> itemsCurrentFi = getItemsSourceAllFi(ent -> {

      if (ent instanceof Fkb) {
        Fkb fkbRow = (Fkb) ent;
        return FiBool.or(fkbRow.getAsBool(getFiColSelection().getFcTxFieldName()), false);
      }

      try {
        return FiBool.convertBooleanElseFalse(PropertyUtils.getNestedProperty(ent, getFiColSelection().getFcTxFieldName()));
      } catch (Exception e) {
        Loghelper.get(getClass()).debug(FiException.exceptiontostring1(e));
        return false;
      }
    });

    List<EntClazz> listSelected = new ArrayList<>(itemsCurrentFi);

    return listSelected;
  }

  public <PrmEntClazz> PrmEntClazz getFilterAsEntity(Class<PrmEntClazz> clazz) {
    return FxEditorFactory.bindFormToEntityByFilterNode(getFiColList(), clazz);
  }

  /**
   * FiCol'un BoFilterLike True ise , string değeri % arasına alır
   *
   * @return
   */
  public Fkb getHeaderFilterAsFkb() {
    return FxEditorFactory.bindFiColListToFkbByFilterNode(getFiColList());
  }

  public EntClazz getHeaderFilterAsEntityGen() {
    return FxEditorFactory.bindFormToEntityByFilterNode(getFiColList(), getEntityClassAuto());
  }

  /**
   * FxTableCol2 objesindeki FiCol alanlarının listesini verir
   *
   * @return
   */
  public List<FiCol> getFiColList() {
    return getListFxTableCol().stream().map(FxTableCol2::getRefFiCol).collect(Collectors.toList());
  }

//  @Deprecated
//  public static Node defAutoEditorClass(List<IFiCol> listColumn) {
//
//    Node nodeGenerated = null;
//
//    for (int i = 0; i < listColumn.size(); i++) {
//
//      IFiCol ifiCol = listColumn.get(i);
//      //ifiCol.setColFilterable(true);
//      boolean boCompDefined = false;
//
//      if (!boCompDefined && ifiCol.getColType() == OzColType.String || ifiCol.getColType() == OzColType.Double || ifiCol.getColType() == OzColType.Integer) {
//        ifiCol.setFilterNodeClass(FxTextField.class.getName());
//        nodeGenerated = FxEditorFactory.generateAndSetFilterNode(ifiCol);
//        boCompDefined = true;
//      }
//
//      if (!boCompDefined && ifiCol.getColType() == OzColType.Date) {
//        ifiCol.setFilterNodeClass(FxDatePicker.class.getName());
//        nodeGenerated = FxEditorFactory.generateAndSetFilterNode(ifiCol);
//        boCompDefined = true;
//      }
//
//      if (!boCompDefined) {
//        ifiCol.setFilterNodeClass(FxTextField.class.getName());
//        nodeGenerated = FxEditorFactory.generateAndSetFilterNode(ifiCol);
//        continue;
//      }
//
//    }
//
//    if (listColumn.size() == 1) return nodeGenerated;
//    return null;
//
//  }

  public static Node defAutoEditorClassByFiCol(List<FiCol> listColumn) {

    Node nodeGenerated = null;

    for (int i = 0; i < listColumn.size(); i++) {

      FiCol fiCol = listColumn.get(i);
      //fiCol.setColFilterable(true);
      boolean boCompDefined = false;

      if (!boCompDefined && fiCol.getColType() == OzColType.String || fiCol.getColType() == OzColType.Double || fiCol.getColType() == OzColType.Integer) {
        fiCol.setFilterNodeClass(FxTextField.class.getName());
        nodeGenerated = FxEditorFactory.generateAndSetFilterNode(fiCol);
        boCompDefined = true;
      }

      if (!boCompDefined && fiCol.getColType() == OzColType.Date) {
        fiCol.setFilterNodeClass(FxDatePicker.class.getName());
        nodeGenerated = FxEditorFactory.generateAndSetFilterNode(fiCol);
        boCompDefined = true;
      }

      if (!boCompDefined) {
        fiCol.setFilterNodeClass(FxTextField.class.getName());
        nodeGenerated = FxEditorFactory.generateAndSetFilterNode(fiCol);
        continue;
      }

    }

    if (listColumn.size() == 1) return nodeGenerated;
    return null;

  }

  public void addAllFxTableColsPlain(List<FxTableCol2> fxTableColList) {

    if (fxTableColList == null) return;

    for (int i = 0; i < fxTableColList.size(); i++) {
      FxTableCol2 fxTableCol = fxTableColList.get(i);
      addFxTableColFi(fxTableCol);
    }

  }

  public FxTableViewV2 addAllFiColsAuto(List<FiCol> listFiCol) {
    for (FiCol fiCol : listFiCol) {
      addFiColAuto(fiCol);
    }
    return this;
  }

  public void addAllFiColsAutoAsFkb(List<FiCol> listFiCol) {
    for (FiCol fiCol : listFiCol) {
      addFiColAutoAsFkb(fiCol);
    }
  }

  public void addAllFicListAutoAsFkb(FicList ficList) {
    for (FiCol fiCol : ficList) {
      addFiColAutoAsFkb(fiCol);
    }
  }

  public void addFiColSelection() {
    FiCol fiTableCol = getFiColSelection();
    addFiColAuto(fiTableCol);
  }

  private FiCol getFiColSelection() {
    FiCol fiCol = new FiCol(getSelectionColName(), getSelectionHeaderName());
    fiCol.setPrefSize(40d);
    fiCol.buiColType(OzColType.Boolean).buiBoEditable(true).buiSumType(OzColSummaryType.CheckBox);
    return fiCol;
  }

  private String getSelectionHeaderName() {
    return "Seç";
  }

  private String getSelectionColName() {
    return "boSecim";
  }

  public FxTableViewV2 addFiColsAuto(FiCol fiCol) {
    addFiColAuto(fiCol);
    return this;
  }

  public void addFiColAuto(FiCol fiCol) {
    FxTableCol2 fxTableCol = new FxTableCol2(fiCol);
    addFxTableColAuto(fxTableCol);
  }

  public void addFiColAutoAsFkb(FiCol fiCol) {
    FxTableCol2 fxTableCol = new FxTableCol2(fiCol);
    addColumnAutoAsFkb(fxTableCol);
    setBoFkbEnabled(true);
  }

  public FxTableViewV2 addAllFxTableCols2Auto(List<FxTableCol2> fxTableColList) {
    for (int i = 0; i < fxTableColList.size(); i++) {
      FxTableCol2 fxTableCol = fxTableColList.get(i);
      addFxTableColAuto(fxTableCol);
    }
    return this;
  }

  public void addFxTableColAuto(FxTableCol2 fxTableCol) {
    // Cell Value Factory and Editor Factory leri ayarlanır
    setupCellValueAndCompFactory(fxTableCol);
    //Loghelperr.getInstance(getClass()).debug(" Fx TableView col id:"+fxTableCol.getId());
    addFxTableColFi(fxTableCol);
  }

  public void addColumnAutoAsFkb(FxTableCol2 fxTableCol) {
    // Cell Value Factory and Editor Factory leri ayarlanır
    setupCellValueAndCompFactoryForFkb(fxTableCol);
    //Loghelperr.getInstance(getClass()).debug(" Fx TableView col id:"+fxTableCol.getId());
    addFxTableColFi(fxTableCol);
  }

  public void setAutoClass() {
    if (this.entityClass == null) {
      try {
        this.entityClass = (Class<EntClazz>) ((ParameterizedType) this.getClass().getGenericSuperclass()).getActualTypeArguments()[0];
      } catch (Exception ex) {
        Loghelper.get(FxTableViewV2.class).error("Generic Tip Sınıfı Tespit Edilirken Hata Oluştu. :" + FiException.exToErrorLog(ex));
      }

    }
  }

  /**
   * Value Factory : Hücreye değerini atar (!!!)
   * <p>
   * Cell (Editor) Factory : Hücreye konulacak componenti hazırlar
   *
   * @param fxTableCol FxTableCol2
   */
  private void setupCellValueAndCompFactory(FxTableCol2 fxTableCol) {
    //Loghelperr.getInstance(getClass()).debug("added "+ fxTableCol.getFieldName());
    fxTableCol.setText(fxTableCol.getRefFiCol().getFcTxHeader());

    // iki nokta (aa..bb) şeklinde de olabilir , tek nokta karışabilir
    if (fxTableCol.getRefFiCol().getFcTxFieldName().contains(".")) {
      //Loghelperr.getInstance(getClass()).debug("Nested:" + fxTableCol.getFiTableCol().getFieldName());
      fxTableCol.setCellValueFactory(new NestedPropertyValueFactory(fxTableCol.getRefFiCol().getFcTxFieldName()));
    } else {
      fxTableCol.setCellValueFactory(new PropertyValueFactory<>(fxTableCol.getRefFiCol().getFcTxFieldName()));
    }

    //bydefault
    FxTableCellCompFactory.setupGeneral(fxTableCol, getEntityClass());
    fxTableCol.setId(fxTableCol.getRefFiCol().getFcTxFieldName());

  }

  private void setupCellValueAndCompFactoryForFkb(FxTableCol2 fxTableCol) {
    //Loghelperr.getInstance(getClass()).debug("added "+ fxTableCol.getFieldName());
    fxTableCol.setText(fxTableCol.getRefFiCol().getFcTxHeader());
    fxTableCol.setCellValueFactory(new FxTableCellValueFactoryForFkb<>(fxTableCol.getRefFiCol().getFcTxFieldName()));

    //bydefault idi
    FxTableCellCompFactory.setupGeneral(fxTableCol, getEntityClass());
    fxTableCol.setId(fxTableCol.getRefFiCol().getFcTxFieldName());
    //fxTableCol.setAutoFormatter(fxTableCol.getFiTableCol().getColType());
  }

  public void addFxTableColFi(FxTableCol2 fxTableCol) {
    getColumns().add(fxTableCol);
    getListFxTableCol().add(fxTableCol);
    setupHeader1ForTableCol(fxTableCol);
  }

  public Object getSelectedItemFi() {
    return getSelectionModel().getSelectedItem();
  }

  public EntClazz getSelectedItemFiGen() {
    return getSelectionModel().getSelectedItem();
  }

  public List<EntClazz> getSelectedItemGenAsListFi() {
    EntClazz selectedItem = getSelectionModel().getSelectedItem();

    List<EntClazz> list = new ArrayList<>();
    if (selectedItem != null) list.add(selectedItem);

    return list;
  }

  public void setActivateEnableLocalFilterAndColsFilterableNullToTrue() {
    getListFxTableCol().forEach(fxTableCol -> {
      if (fxTableCol.getRefFiCol().getBoFilterableLocal() == null) fxTableCol.getRefFiCol().setBoFilterableLocal(true);
    });
    setBoEnableLocalFilterEditor(true);
    activateFilters();
  }


  public void setFxColsFilterable(Boolean boFilterable) {
    getListFxTableCol().forEach(fxTableCol -> {
      fxTableCol.getRefFiCol().setBoFilterableLocal(boFilterable);
    });
  }

  public FilteredList<EntClazz> getItemsSourceCurrentFi() {
    return getFilteredList();
  }

  public FilteredList<EntClazz> getItemsSourceCurrentFi(Predicate<EntClazz> predFilter) {
    return getFilteredList().filtered(predFilter);
  }

  /**
   * Filtrelen-me-miş orijinal listeyi verir
   *
   * @return
   */
  public ObservableList<EntClazz> getItemsSourceAllFi() {
    // currentList
    return getFilteredList().getSource();
  }

  public List<EntClazz> getItemsAllClonedFi() {
    // currentList
    List<EntClazz> listClone = new ArrayList<>();
    for (Object entClazz : getFilteredList().getSource()) {
      EntClazz entClazz1 = (EntClazz) FiReflection.cloneObject(entClazz);
      listClone.add(entClazz1);
    }
    return listClone;
  }

  public ObservableList getFiSourceList() {
    return getFilteredList().getSource();
  }

  /**
   * Filtrelenmemiş orijinal liste üzerinden filitreleme yapar
   *
   * @param predFilter
   * @return
   */
  public FilteredList<EntClazz> getItemsSourceAllFi(Predicate<EntClazz> predFilter) {
    FilteredList<EntClazz> filtered = getFilteredList().getSource().filtered(predFilter);
    return filtered;
  }

  @Override
  public void refresh() {
    try {
      super.refresh();
      executeFiltersLocalAndExtra();
      updateStatusBar();
      updateSummary();
    } catch (Exception ex) {
      Loghelper.get(getClass()).error("FxTableView refresh hata:" + FiException.exToErrorLog(ex));
    }

  }

  public void refreshTableFiAsyn() {
    Platform.runLater(this::refresh);
  }

  public FxLabel getFiLblFooterRowCount() {
    if (getFxTableMig() != null) {
      return getFxTableMig().getLblRowCount();
    }
    return null;
  }

  public FxLabel getFiLblFooterMessage() {
    if (getFxTableMig() != null) {
      return getFxTableMig().getLblFooterMsg();
    }
    return null;
  }


  public void onRowDoubleClickEventFi(Consumer<TableRow> doubleClickEvent) {

    if (doubleClickEvent == null) return;
    //getMapTableRowEvents().remove(TableRowActions.DoubleClick);
    getMapTableRowEventsInitSetup().put(FiFxTableRowActions.DoubleClick, doubleClickEvent);

  }


  /**
   * Event tanımları rowfactory de yapıldı, herhangi aktive etme işlemi gerekmez.
   *
   * @param doubleClickEvent
   */
  public void onRowDoubleClickEventByEntityFi(Consumer<EntClazz> doubleClickEvent) {

    if (doubleClickEvent == null) return;
    //getMapTableRowEvents().remove(TableRowActions.DoubleClick);
    getMapTableRowEventsByEntity().put(FiFxTableRowActions.DoubleClick, doubleClickEvent);

  }

  public void removeRowDoubleClickEvent() {
    if (getMapTableRowEventsInitSetup().containsKey(FiFxTableRowActions.DoubleClick))
      getMapTableRowEventsInitSetup().remove(FiFxTableRowActions.DoubleClick);
  }

  public void setupRowFactory() {

    if (this.mapTableRowEvents == null) {
      this.mapTableRowEvents = new HashMap<>();
      this.mapTableRowEventsByEntity = new HashMap<>();
    }

    setRowFactory(tblview -> {

      TableRow tableRow = new TableRow(){
        @Override
        protected void updateItem(Object item, boolean empty) {
          super.updateItem(item, empty);

          if (getFnRowHighlight()!=null) {
            getFnRowHighlight().accept(this,empty,item);
          }

        }
      };  // TableRow<Entity>

      tableRow.setOnMouseClicked(event -> {

        if (event.getClickCount() == 2 && (!tableRow.isEmpty())) {
          if (this.mapTableRowEvents.containsKey(FiFxTableRowActions.DoubleClick)) {
            this.mapTableRowEvents.get(FiFxTableRowActions.DoubleClick).accept(tableRow);
          }

          if (this.mapTableRowEventsByEntity.containsKey(FiFxTableRowActions.DoubleClick)) {
            EntClazz entClazz = (EntClazz) tableRow.getItem();
            this.mapTableRowEventsByEntity.get(FiFxTableRowActions.DoubleClick).accept(entClazz);
          }
        }

      });
      return tableRow;

    });

  }

  private void activateFilters() {
    for (FxTableCol2 fxTableCol : getListFxTableCol()) {
      activateFilterSearch(fxTableCol);
    }
  }

  @FiDraft
  @Deprecated
  public void activateHeader(FxTableColDep fxTableColDep) {

  }

  /**
   * FiCol.filterNode'a changeListener eklenerek gerekli filtreleme yapmasını sağlamak
   *
   * @param fxTableCol
   */
  private void activateFilterSearch(FxTableCol2 fxTableCol) {

    // Col Filterable değilse, hiçbir işlem yapılmaz
    if (FiBool.isFalse(fxTableCol.getRefFiCol().getBoFilterableLocal())) {
      return;
    }

    // Aşağıda şartlar olursa Filtreleme etkin oluyor, Header Eklenmemişse eklenir.
    if (getEnableLocalFilterEditorNtn() || getEnableRemoteFilterEditorNtn() || FiType.isTrue(fxTableCol.getRefFiCol().getBoFilterableLocal()) || FiType.isTrue(fxTableCol.getRefFiCol().getBoFilterableRemote())) {
      // filter Node eklenmemişse Header Setup edilir.
      if (fxTableCol.getRefFiCol().getColFilterNode() == null) {
        setupHeader1ForTableCol(fxTableCol);
      }

    }

    boolean boColFilterableLocal = checkColFilterableLocal(fxTableCol);

    //Loghelper.get(getClass()).debug("Col: " + fxTableCol.getRefFiColNtn().getFcTxFieldName() + " boColFilterableLocal:" + boColFilterableLocal);

    if (boColFilterableLocal) {
      // Loghelperr.getInstance(getClass()).debug("Local Filter enabled");

      // Filter Node içindeki değer filterLocal fonk'a verilerek tabloda filtreleme yapılır.
      Consumer<String> fnFilterLocal = this::execFilterLocal;

      // MEDFIX bu ayarlara çekilebilir milisaniye ayarı (tek seferlik ayarlar okumalı)
      // Filter node değişimi tetikleme
      FxEditorFactory.registerTextPropertyWithDurationForFilterNode(fxTableCol.getRefFiCol(), fnFilterLocal, 750);
    }

    // 20-02-2020 çıkarıldı enter event zaten setupHeaderFilterNode 'da set ediliyor
    // if (checkColFilterableRemote(fxTableCol)) {
    // // new FxEditorFactory().registerEnterFnForFilterNode(fxTableCol.getFiTableCol(), getColFilterNodeEnterEvent());
    // }

  }

  /**
   * Sütunun başlık componentini (Header) ve
   * <p>
   * eklenecek filtre componenti (TextField,DatePicker vs) hazırlar
   *
   * @param fxcol
   */
  private void setupHeader1ForTableCol(FxTableCol2 fxcol) {

    //if (fxcol.getOzTableCol().getFiPaneHeader() != null) return;
    FxLabel lblHeader = new FxLabel(fxcol.getRefFiCol().getFcTxHeader());
    lblHeader.setStyle("-fx-padding: 2px;");
    lblHeader.setWrapText(false); // true idi
    lblHeader.setAlignment(Pos.CENTER);
    lblHeader.setTextAlignment(TextAlignment.CENTER);

    //StackPane stack = new StackPane();
    FxMigPane migColHeader = new FxMigPane("insets 0,gap 0 0");
    //migColHeader.setAlignment(Pos.TOP_LEFT);

    //migColHeader.getChildren().add(lblHeader);
    migColHeader.add(lblHeader, "span");

    migColHeader.prefWidthProperty().bind(fxcol.widthProperty().subtract(5));
    lblHeader.prefWidthProperty().bind(migColHeader.prefWidthProperty());

    //fxcol.setFiHeaderAsVbox(migColHeader, fxcol);
    fxcol.getRefFiCol().setPaneHeader(migColHeader);
    fxcol.setText(fxcol.getRefFiCol().getFcTxHeader());

    if (checkColFilterableLocal(fxcol) || checkColFilterableRemote(fxcol)) {
      fxcol.getRefFiCol().setBoFilterableLocal(true);
      setupHeader2ForFilterNode(fxcol);
    }

    Boolean isExistSummaryNode = false;
    for (FxTableCol2 fxTableCol2 : getListFxTableCol()) {
      if (fxTableCol2.getRefFiCol().getSummaryType() != null) {
        isExistSummaryNode = true;
      }
    }

    if (getEnableSummaryHeaderNtn()) { //&& fxcol.getFiTableCol().getSummaryType()!=null
      //Loghelper.get(getClass()).debug("Summary Node eklenecek FiColFieldName:"+fxcol.getFiCol().getHeaderName());
      setupHeaderSummaryNode(fxcol);
    }

    fxcol.setGraphic(fxcol.getRefFiCol().getPaneHeader());

    //fxcol.setStyle("-fx-table-header-alignment: top-left;");
    setPropHeaderChange(true);

  }


  private void setupHeader2ForFilterNode(FxTableCol2 fxTableCol) {

    // filterable degilse yapma

    //Loghelperr.getInstance(getClass()).debug(" Fi Header Setup:" + fxTableCol.getFiHeader());

    //if (fxTableCol.getColFxNode() == null) {
    FxMigPane migHeader = fxTableCol.getRefFiCol().getPaneHeader();
    Node node = null;
    node = defAutoEditorClassByFiCol(Collections.singletonList(fxTableCol.getRefFiCol()));
    if (node == null) node = new FxLabel("");
    node.setId("filterNode");

    if (FiBool.isFalse(fxTableCol.getRefFiCol().getBoFilterableLocal())) {
      //Loghelperr.getInstance(getClass()).debug("Node Filter Pasif");
      node.setDisable(true);
    }

    node.getStyleClass().add(getHeaderFilterNodeStyleClass());

    migHeader.addGrowXPushXSpan(node);
    fxTableCol.getRefFiCol().setColFilterNode(node);
    //FxEditorFactory.registerKeyEventForNode(node,fxTableCol.getFiTableCol().getColFilterNodeClass(),getColFilterKeyDownEvent());
    // UBOM header componetlerde event triggers
    node.addEventHandler(KeyEvent.KEY_PRESSED, getColFilterNodeKeyDownEventInit());
    node.addEventHandler(KeyEvent.KEY_PRESSED, getColFilterNodeEnterEventWrapper());

    activateFilterSearch(fxTableCol);
  }

  private void setupHeaderSummaryNode(FxTableCol2 fxcol) {

    if (fxcol.getRefFiCol().getSummaryType() == null) {

      //Loghelper.get(getClass()).debug("Summary Node belirlenmemiş.Genel Boş Label Eklenir." + fxcol.getFiCol().getFieldName());

      FxLabel lblSummary = new FxLabel("");

      //lblSummary.setStyle("-fx-padding: 1px;");
      //lblSummary.getStyleClass().add(headerSummaryClass);
      lblSummary.setWrapText(false);
      //lblSummary.setAlignment(Pos.CENTER_LEFT);
      //lblSummary.setTextAlignment(TextAlignment.RIGHT);
      lblSummary.prefWidthProperty().bind(fxcol.getRefFiCol().getPaneHeader().prefWidthProperty());
      fxcol.getRefFiCol().setSummaryLabelNode(lblSummary);
      fxcol.getRefFiCol().setSummaryNode(lblSummary);

      //fxcol.getFiPaneHeader().getChildren().add(lblSummary);
      fxcol.getRefFiCol().getPaneHeader().add(lblSummary, "span");

      return;
    }

    // Filtre editor node eklenmemişse, eklensin
    if (fxcol.getRefFiCol().getColFilterNode() == null) setupHeader2ForFilterNode(fxcol);

    if (fxcol.getRefFiCol().getSummaryType() == OzColSummaryType.CheckBox) {

      FxMigPane pane = new FxMigPane("insets 0");

      FxCheckBox fxCheckBox = new FxCheckBox();

      fxcol.getRefFiCol().setSummaryNode(fxCheckBox);
      fxcol.getRefFiCol().setSummaryCheckBox(fxCheckBox);

      fxCheckBox.setOnAction(event -> {

        Boolean boStatus = fxCheckBox.isSelected();

        getItemsSourceAllFi().forEach(ent -> {

          Boolean disabledSelection = false;

          if (fxcol.getRefFiCol().getPredEditorDisable() != null && fxcol.getRefFiCol().getPredEditorDisable().test(ent)) {
            disabledSelection = true;
          }

          if (!disabledSelection) {
            String fieldName = fxcol.getRefFiCol().getFcTxFieldName();
            try {
              PropertyUtils.setNestedProperty(ent, fieldName, false);
            } catch (IllegalAccessException | InvocationTargetException e) {
              //e.printStackTrace();
              Loghelper.get(getClass()).error(FiException.exTosMain(e));

            } catch (NoSuchMethodException e) {
              //e.printStackTrace();
              Loghelper.get(getClass()).error(FiException.exTosMain(e));
              Loghelper.get(getClass()).debug("Setter Metodu Mevcut Degil !!! Alan Adı: " + fieldName);
            }
          }
        });

        getItemsSourceCurrentFi().forEach(ent -> {

          Boolean disabledSelection = false;

          if (fxcol.getRefFiCol().getPredEditorDisable() != null && fxcol.getRefFiCol().getPredEditorDisable().test(ent)) {
            disabledSelection = true;
          }

          if (!disabledSelection) {
            String fieldName = fxcol.getRefFiCol().getFcTxFieldName();
            try {
              PropertyUtils.setNestedProperty(ent, fieldName, boStatus);
            } catch (IllegalAccessException | InvocationTargetException e) {
              //e.printStackTrace();
              Loghelper.get(getClass()).error(FiException.exTosMain(e));
            } catch (NoSuchMethodException e) {
              //e.printStackTrace();
              Loghelper.get(getClass()).error(FiException.exTosMain(e));
              Loghelper.get(getClass()).debug("Setter Metodu Mevcut Degil !!! Alan Adı: " + fieldName);
            }
          }


        });

        refreshTableFiAsyn();
      });

      fxCheckBox.setAlignment(Pos.CENTER);
      pane.add(fxCheckBox, "span,push,align 50%");

      //fxcol.getFiPaneHeader().getChildren().add(pane);
      fxcol.getRefFiCol().getPaneHeader().add(pane, "span,grow");
      return;
    }

    FxLabel lblSummary = new FxLabel("");
    //Loghelper.get(getClass()).debug("Summary Node Alanı açılacak.:" + fxcol.getFiCol().getFieldName());

    //lblSummary.setStyle("-fx-padding: 1px;");
    lblSummary.getStyleClass().add(getHeaderSummaryClass());
    lblSummary.setWrapText(false);
    lblSummary.setAlignment(Pos.CENTER_LEFT);
    //lblSummary.setTextAlignment(TextAlignment.RIGHT);
    lblSummary.prefWidthProperty().bind(fxcol.getRefFiCol().getPaneHeader().prefWidthProperty());
    fxcol.getRefFiCol().setSummaryLabelNode(lblSummary);
    fxcol.getRefFiCol().setSummaryNode(lblSummary);

    //fxcol.getFiPaneHeader().getChildren().add(lblSummary);
    fxcol.getRefFiCol().getPaneHeader().add(lblSummary, "span");

  }

  public void setItemsAsFilteredList(List listTable) {
    setItemsAsFilteredListMain(listTable);
  }

  public void setItemsAsFilteredListMain(Collection dataList) {

    if (dataList == null) dataList = new ArrayList();

    FilteredList filteredList = new FilteredList(FXCollections.observableArrayList(dataList), getFilterPredicatesAll());
    setFilteredListFi(filteredList);

    SortedList sortableData = new SortedList<>(filteredList);
    setItems(sortableData);
    sortableData.comparatorProperty().bind(this.comparatorProperty());

    eventsAfterTableViewDataChange();
  }

  public void setItemsAsFilteredListGen(List<EntClazz> listTable) {
    setItemsAsFilteredList(listTable);
  }

  public void setItemsAsFilteredCollectionAsyn(Collection listTable) {
    Platform.runLater(() -> {
      setItemsAsFilteredCollection(listTable);
    });
  }

  public void setItemsAsFilteredCollection(Collection listTable) {

    if (listTable == null) listTable = new ArrayList<>();

    FilteredList<EntClazz> filteredList = new FilteredList(FXCollections.observableArrayList(listTable), getFilterPredicatesAll());
    setFilteredListFi(filteredList);

    SortedList sortableData = new SortedList<>(filteredList);
    setItems(sortableData);
    sortableData.comparatorProperty().bind(this.comparatorProperty());

    if (getBoConfigAutoScrollToLastNtn()) scrollToLastForFilteredList();

    eventsAfterTableViewDataChange();

  }

  public void setItemsAsFilteredListAsync(List listData) {

    Platform.runLater(() -> {
      setItemsAsFilteredList(listData);
    });

  }

  public void setItemsAsFilteredListAsync(List listTable, Integer lnTotalSize) {

    if (lnTotalSize != null) {
      setLnTotalSize(lnTotalSize);
    }

    setItemsAsFilteredListAsync(listTable);

  }

  public void setItemsAsFilteredListAsync2(List listData) {

    if (listData == null) {
      listData = new ArrayList();
    }

    if (listData.isEmpty()) {
      FxDialogShow.showPopInfo("Tabloya Eklenecek Veri Yok.");
    }

    List finalListTable = listData;

    Platform.runLater(() -> {
      setItemsAsFilteredList(finalListTable);
    });

  }




  /**
   * Tablonun içinde bulunan satırları filtreler
   *
   * @param newValue
   */
  private void execFilterLocal(Object newValue) {

    //ObservableValue<? extends String> observable, String oldValue, String newValue, String fieldName
    //System.out.println("text:"+ newValue);

    //Loghelper.get(getClass()).debug("Filter Lokal Çalıştı");

    Predicate predFilterLocal = ent -> {

      Predicate predAllCols = ent2 -> true;

      //FiBool logSingleShow = new FiBool(false);
      for (FxTableCol2 fxTableColumn : getListFxTableCol()) {

        // sütun filtrelenebilir olması gerekir
        if (checkColFilterableLocal(fxTableColumn)) {

          // !!! true dönünce sonuca eklenir. (filtreden geçer)
          // !!! false dönerse sonuca eklenmez. (filtreden geçmez)
          // filterCheckResult false olursa filtreden geçmez , sonuca girmez.

          // !!!!!!!!!
          // true yakalarsa continue olacak , kontrole devam edecek
          // false yakalarsa return yapılacak , sonuca dahil edilmeyecek

          // Filter editor boşluk olunca onu integer çevirdiğinde null olarak dönüş yapar
          FiCol refFiCol = fxTableColumn.getRefFiCol();
          String txFilterValue = FxEditorFactory.getValueOfFilterNodeAsString(refFiCol);

          // Filtre değeri boş ise filtreleme yapılmaz
          if (FiString.isEmpty(txFilterValue)) {
            continue;
          }

          //Loghelperr.getInstance(getClass()).debug(" field"+ fxTableCol.getFieldName());
          Object objFilterValue = FxEditorFactory.getNodeObjValueByFilterNode(refFiCol);
          // fxTableCol.getTxfFilter().getText();

          // Tablonun içinde hücre değeri (getProperty Fkb'de de çalışıyor)
          Object objCellValue = FiReflection.getProperty(ent, refFiCol.getFcTxFieldName()); // null;

          //Loghelper.get(getClass()).debug(String.format("Filter Lokal %s.objFilterValue = %s ", fxTableColumn.getRefFiColNtn().getFcTxFieldName(), objFilterValue));
          //Loghelper.get(getClass()).debug("Col objCellValue:"+ fxTableColumn.getRefFiColNtn().getFcTxFieldName() +"="+objCellValue);
          //Loghelper.get(getClass()).debug("Col Type:"+ fxTableColumn.getRefFiColNtn().getFcTxFieldName() +"="+objCellValue.getClass().getSimpleName());

//          if (FiBool.isTrue(getBoFkbEnabled())) {
//            if (ent instanceof Fkb) {
//              //Loghelper.get(getClass()).debug("FiKeybean Row Instance");
//              Fkb fkbEnd = (Fkb) ent;
//              objCellValue = fkbEnd.getAsObj(refFiCol.getFcTxFieldName());
//            }
//          } else {
//            objCellValue = FiReflection.getProperty(ent, refFiCol.getFcTxFieldName());
//          }

//                    if (objCellValue != null) {
//                        Loghelper.get(getClass()).debug("Filter CellValue:" + objCellValue + objCellValue.getClass().getSimpleName());
//                    }else {
//                        Loghelper.get(getClass()).debug("Filter CellValue null");
//                    }

          //Loghelper.get(getClass()).debug("Filter CellValue:" + objCellValue);

          // !!!!! CellValue Null gelmişse, cellValue yu override edebiliriz türüne göre
          if (objCellValue == null) {

            // FIXME dogruluğu tekrar incelenmeli
            // Boolean için null değer false olarak yorumlandı
            if (refFiCol.getColType() == OzColType.Boolean) {
              objCellValue = false;
            }

          } // end if - cellValue == null

          // Özel Aramalar (! ,!! ) ve Boşluk Aramaları
          //Loghelperr.getInstance(getClass()).debug("Instance Type" );
          //Loghelperr.getInstance(getClass()).debug("ozel kontrol:[" + txFilterValue + "]");

          if (txFilterValue.equals("!") || txFilterValue.matches("^\\s+")) {

            if (FiString.isEmptyToStringWithTrim(objCellValue)) {
              //filterCheckResult = true;
              continue;
            } else {
              //filterCheckResult = false;
              predAllCols = predAllCols.and(entTmp -> false);
              //continue
              break;
            }
          }

          if (txFilterValue.equals("!!")) {

            if (FiString.isEmptyToStringWithTrim(objCellValue) || objCellValue.toString().matches("^\\s+")) {
              //filterCheckResult = false;
              predAllCols = predAllCols.and(entTmp -> false);
//								continue;
              break;
            } else {
              //filterCheckResult = true;
              continue;
            }

          }


          if (objCellValue instanceof String) {
            // Loghelper.get(getClass()).debug("string filter check");

            Boolean filterStringCheck = filterCheckForString(objCellValue, objFilterValue);
            //Loghelper.get(getClass()).debug("Filter String Check Result:" + filterStringCheck);
            if (!filterStringCheck) {
              predAllCols = predAllCols.and(entTmp -> false);
              break;
            }
            continue;
          }

          if (objCellValue instanceof Date) {

            // objCellValue dolu gelip, objFilterValue yoksa kontrol edilemez, sonuca dahil edilir
            if (objFilterValue == null) continue;

            //FiConsole.printObjectDefiniton(objFilterValue,"objFilterValue");

            // filterValue dolu olup, cell value boş olursa , sonuca dahil edilmez

            Date dtCellValue = (Date) objCellValue;

            String strDateCell = FiDate.tosAsYmd(dtCellValue);
            String strDateFilter = "";

            if (objFilterValue instanceof Date) {
              strDateFilter = FiDate.tosAsYmd((Date) objFilterValue);
            } else {
              strDateFilter = objFilterValue.toString();
            }

            //Loghelperr.logSingle("DateCh",getClass(),"Date Cell Value"+ strDateCell + "   : Filter Value :" + strDateFilter );
            //if (!dtCellValue.equals(objFilterValue)) filterCheckResult = false;

            if (!strDateFilter.isEmpty() && !strDateCell.equals(strDateFilter)) {
              //filterCheckResult = false;
              predAllCols = predAllCols.and(entTmp -> false);
              break;
            }

            continue;

          }

          // BigDecimal, Double çevrilir
          if (objCellValue instanceof BigDecimal) {
            BigDecimal bdCellValue = (BigDecimal) objCellValue;
            objCellValue = bdCellValue.doubleValue();
          }

          // Double değer kontrolü
          // Not : instanceof olduğu için objCellValue null gelmez
          if (objCellValue instanceof Double
              || objCellValue instanceof Float) {

            //Loghelper.get(getClass()).debug("Double-Float filter check");

            // objCellValue dolu gelip, objFilterValue yoksa kontrol edilemez, sonuca dahil edilir
            if (objFilterValue == null) continue;

            Double dbCellValue = (Double) objCellValue;
            String txDbCellValue = FiNumber.formatNumberPlain(dbCellValue);
            txDbCellValue = txDbCellValue.replace("-", "");

            if (!FiString.isEmptyTrim(refFiCol.getTxFilterType())) {
              //Loghelper.get(getClass()).debug("! filter ına girdi");
              //txFilterValue.charAt(0) == '>'
              if (refFiCol.getTxFilterType().equals(FimFicTxFilterType.greaterThan().getTxKey())) {
                if (dbCellValue >= (Double) objFilterValue) {
                  //return filterCheckResult;
                  continue;
                } else {
                  //return false;
                  predAllCols = predAllCols.and(entTmp -> false);
                  //continue;
                  break;
                }
              }

//                            if (txFilterValue.charAt(0) == '<') {
//                                if (dbCellValue <= (Double) objFilterValue) {
//                                    //return filterCheckResult;
//                                    continue;
//                                } else {
//                                    //return false;
//                                    predAllCols = predAllCols.and(entTmp -> false);
//                                    //continue;
//                                    break;
//                                }
//                            }

            }

            if (txFilterValue.matches("^![0-9]*")) {
              //Loghelper.get(getClass()).debug("! filter ına girdi");
              if ((Double) objFilterValue == 0d) {
                if (Math.abs(dbCellValue - (Double) objFilterValue) < 0.10) {
                  //return false;
                  predAllCols = predAllCols.and(entTmp -> false);
                  break;
                }
                continue;
              }

              // değeri eşit olanlar dahil edilmeyecek
              if (dbCellValue == objFilterValue) {
                predAllCols = predAllCols.and(entTmp -> false);
                break;
              }
              continue;
            }

            if (txFilterValue.matches("^[><][1-9]?[0-9]*")) {
              //Loghelper.get(getClass()).debug("! filter ına girdi");
              if (txFilterValue.charAt(0) == '>') {
                if (dbCellValue >= (Double) objFilterValue) {
                  //return filterCheckResult;
                  continue;
                } else {
                  //return false;
                  predAllCols = predAllCols.and(entTmp -> false);
                  //continue;
                  break;
                }
              }

              if (txFilterValue.charAt(0) == '<') {
                if (dbCellValue <= (Double) objFilterValue) {
                  //return filterCheckResult;
                  continue;
                } else {
                  //return false;
                  predAllCols = predAllCols.and(entTmp -> false);
                  //continue;
                  break;
                }
              }

            }


            // Filter Value

            // W1 Double çevirmeli Yöntem
            //Double dblFilter = (Double) objFilterValue;
            //String txFilter = new FiNumber().formatNumberPlain(dblFilter);  //objFilterValue.toString().replaceAll("\\.0$","");
            // ///////////////////////

            //String valueFilter2 = objFilterValue.toString().replaceAll("(<|>)","");

            // Loghelperr.logSingle("filter1",getClass(),"value filter :"+ valueFilter2);
            // W2 Expo Number To String
            String txFilter = FiNumber.formatStringExpoNumber(objFilterValue.toString());

            //Loghelperr.getInstance(getClass()).debug(String.format("Double Obj Value : %s , Filter Value: %s",txDbCellValue,txFilter));
            if (!txDbCellValue.toString().matches(txFilter + ".*")) {
              //filterCheckResult = false;
              predAllCols = predAllCols.and(entTmp -> false);
              //continue;
              break;
            }
            continue;


//						if (filterCheckResult) {
//							continue;
//						} else {
//							predAllCols.and(entTmp -> false);
//							continue;
//							//return filterCheckResult;
//						}

          }

          if (objCellValue instanceof Integer || objCellValue instanceof Short) {

            //Loghelper.get(getClass()).debug("Filter Local Integer-Short Çalıştı ObjFilterValue :" + objFilterValue);

            // objCellValue dolu gelip, objFilterValue yoksa kontrol edilemez, sonuca dahil edilir
            if (objFilterValue == null) continue;

            String txValueCol = objCellValue.toString();
            String txFilter = objFilterValue.toString(); //new FiNumber().formatStringExpoNumber(objFilterValue.toString());
            txFilter = txFilter.replace(" ", "\\s");
            //Loghelperr.getInstance(getClass()).debug(String.format("Double Obj Value : %s , Filter Value: %s",txValueCol,txFilter));

            // integer,short'tan büyük olduğu için genişletme yapar
            Integer valueCol = null;
            if (objCellValue instanceof Short) {
              valueCol = Integer.valueOf((Short) objCellValue);
            } else {
              valueCol = (Integer) objCellValue;
            }

            if (txFilterValue.matches("^[><][1-9]?[0-9]*")) {
              //Loghelper.get(getClass()).debug("! filter ına girdi");
              if (txFilterValue.charAt(0) == '>') {
                if (valueCol >= (Integer) objFilterValue) {
                  //return filterCheckResult;
                  continue;
                } else {
                  //return false;
                  predAllCols = predAllCols.and(entTmp -> false);
                  //continue;
                  break;
                }
              }

              if (txFilterValue.charAt(0) == '<') {
                if (valueCol <= (Integer) objFilterValue) {
                  //return filterCheckResult;
                  continue;
                } else {
                  //return false;
                  predAllCols = predAllCols.and(entTmp -> false);
                  //continue;
                  break;
                }
              }

            }

            if (!txValueCol.matches(txFilter + ".*")) {
//							filterCheckResult = false;
//							return filterCheckResult;
              predAllCols = predAllCols.and(entTmp -> false);
              //continue;
              break;
            }

            continue;

//						if (filterCheckResult) {
//							continue;
//						} else {
//							return filterCheckResult;
//							predAllCols.and(entTmp -> false);
//							continue;
//						}

          }

          if (objCellValue instanceof Boolean) {

            objFilterValue = FiBool.convertBooleanElseValue(objFilterValue, null);

            //FiConsole.printObjectDefinitonLimityByClass(objFilterValue, "Filter Value", getClass());

            // objCellValue dolu gelip, objFilterValue yoksa kontrol edilemez, sonuca dahil edilir
            if (objFilterValue == null) continue;

            //Loghelperr.getInstance(getClass()).debug(" Obj Filter :" + objFilterValue + " Obj Cell Value" + objCellValue.toString());

            //if (objCellValue == null) objCellValue = false;
            Boolean boCellValue = FiBool.convertBooleanElseFalse(objCellValue);

            //FiConsole.printObjectDefinitonLimityByClass(boCellValue, "Bo Cell Value", getClass());

            Boolean boFilterValue = (Boolean) objFilterValue;

            if (!boFilterValue.equals(boCellValue)) {
              predAllCols = predAllCols.and(entTmp -> false);
              break;
            }
            continue;
          }

          // son kontrol
          if (objFilterValue != null && objCellValue == null) {
//						filterCheckResult = false;
//						return filterCheckResult;
            predAllCols = predAllCols.and(entTmp -> false);
            //continue;
            break;
          }
        }

      } // end of For

      //Loghelperr.getInstance(getClass()).debug("-----------");
      return predAllCols.test(ent); //filterCheckResult;
    };
    setPredFilterLocalThenUpdate(predFilterLocal);
    //eventsAfterTableViewDataChange();
  }


  private boolean checkColFilterableLocal(FxTableCol2 fxTableColumn) {

    if (FiBool.isFalse(fxTableColumn.getRefFiCol().getBoFilterableLocal())) {
      //Loghelper.get(getClass()).debug("checkColFilterableLocal LocFilterable False:"+ fxTableColumn.getRefFiCol().getOfcTxFieldName());
      return false;
    }

    // fiCol.colFilterable true ise ve enableLocalFilterEditor false edilmemişse
    if (FiBool.isTrue(fxTableColumn.getRefFiCol().getBoFilterableLocal()) && !FiBool.isFalse(getEnableLocalFilterEditorNtn())) {
      //Loghelper.get(getClass()).debug("FiTableCol Lokal ColFilterable is True :" + fxTableColumn.getRefFiCol().getOfcTxFieldName());
      return true;
    }

    // enableLocalFilterEditor true edilmiş  ( ficol.colFilterable false edilmemişse yukarıda şart saglanmış zaten)
    //Loghelperr.getInstance(getClass()).debug("Enable Local Filter True");
    return getEnableLocalFilterEditorNtn();
  }

  private boolean checkColFilterableRemote(FxTableCol2 fxTableColumn) {

    //if (FiBoolean.isTrue(fxTableColumn.getFiTableCol().getColFilterable()) && !FiBoolean.isFalse(getEnableRemoteFilterEditor())) return true;

    if (getEnableRemoteFilterEditorNtn() && !FiBool.isFalse(fxTableColumn.getRefFiCol().getBoFilterableLocal())) {
      return true;
    }

    return false;
  }

  private Boolean filterCheckForString(Object objCellValue, Object objFilterValue) {

    // objFilterValue yoksa kontrol edilemez, sonuca dahil edilir
    if (objFilterValue == null) return true;

    // filter value varken, cellvalue null ise sonuca dahil olamaz.
    if (objCellValue == null) {
      return false;
      //filterCheckResult = false;
      //return filterCheckResult;
    }

    //Loghelperr.getInstance(getClass()).debug("Obj Value"+ objCellValue.toString());

    String txCellValue = (String) objCellValue;
    String txFilterValueLower = objFilterValue.toString().toLowerCase();

    String regexPattern = null;
    if (txFilterValueLower.trim().equals("")) {
      regexPattern = "\\s*";
    } else {
      txFilterValueLower = txFilterValueLower.replace("*", ".*");
      txFilterValueLower = txFilterValueLower.replace("%", ".*");
      txFilterValueLower = txFilterValueLower.replace(" ", "\\s");
      regexPattern = ".*" + txFilterValueLower + ".*";
      //Loghelper.get(getClass()).debug("Regex:" + txFilterValueLower);
    }

    if (!txCellValue.toLowerCase().matches(regexPattern)) {
      //filterCheckResult = false;
      return false;
    }

    return true;

  }

  public void updateStatusBar() {

    //Loghelperr.debugLog(getClass(), "update status barr");

    if (getFxTableMig() != null) {
      Platform.runLater(() -> {
        getFxTableMig().getLblRowCount().setText(" Kayıt Sayısı : " + getFilteredList().size());
      });
    }

    if (getFnSummaryChanged() != null) {
      getFnSummaryChanged().run();
    }

  }

  public void updateSummary() {

    // Tabloda veri yoksa toplam hesaplanmaz
    if (getFilteredList() == null || getFilteredList().size() == 0) {
      if (getEnableSummaryHeaderNtn()) {
        getListFxTableCol().forEach(fxTableCol -> {
          if (fxTableCol.getRefFiCol().getSummaryLabelNode() != null && fxTableCol.getRefFiCol().getSummaryType() != null) {
            Platform.runLater(() -> {
              fxTableCol.getRefFiCol().getSummaryLabelNode().setText("");
              new FxTableModal().styleSummaryLabel(fxTableCol.getRefFiCol().getSummaryLabelNode(), fxTableCol);
            });
          }
        });
      }
      return;
    }

    //Loghelperr.debugLog(getClass(), "update summary");

    if (getEnableSummaryHeaderNtn()) {
      //Loghelper.get(getClass()).debug("Tablonun Sütunlar için özet Fonksiyonu çalışacak");

      FiReportConfig fiReportConfig = new FiReportConfig();
      for (FxTableCol2 fxTableCol : getListFxTableCol()) {
        if (fxTableCol.getRefFiCol().getSummaryLabelNode() != null && fxTableCol.getRefFiCol().getSummaryType() != null) {
          Platform.runLater(() -> {
            String sumValue = FiNumber.formatNumber(FxTableModal.calcSummaryValue(getFilteredList(), fxTableCol.getRefFiCol(), fiReportConfig, FiBool.isTrue(getBoFkbEnabled())));
            fxTableCol.getRefFiCol().getSummaryLabelNode().setText(sumValue);
            new FxTableModal().styleSummaryLabel(fxTableCol.getRefFiCol().getSummaryLabelNode(), fxTableCol);
          });
        }
      }
    }

  } // end of updateSummary

  public FxTableCol2 getColumnByID(String colID) {

    //ObservableList<TableColumn<S, ?>> columns = getColumns();

    for (FxTableCol2 fxTableCol : getListFxTableCol()) {
      if (fxTableCol.getId().equals(colID)) {
        return fxTableCol;
      }

    }
    return null;
  }

  public FxTableCol2 getColumnByFieldName(String fieldName) {

    for (FxTableCol2 fxTableCol : getListFxTableCol()) {
      if (fxTableCol.getRefFiCol().getFcTxFieldName().equals(fieldName)) {
        return fxTableCol;
      }
    }

    return null;
  }

  public TableColumn getColumnByFieldName1(String fieldName) {

    for (TableColumn tableColumn : getColumns()) {
      if (FiString.orEmpty(tableColumn.getId()).equals(fieldName)) {
        return tableColumn;
      }
    }

    return null;
  }

  public List<FxTableCol2> getListFxTableCol() {
    if (listFxTableCol == null) {
      listFxTableCol = new ArrayList<>();
    }
    return listFxTableCol;
  }

  private void setListFxTableCol(List<FxTableCol2> listFxTableCol) {
    this.listFxTableCol = listFxTableCol;
  }

  public Map<String, Object> getStyleMap() {
    if (this.styleMap == null) styleMap = new HashMap<>();
    return styleMap;
  }

  public void setStyleMap(Map<String, Object> styleMap) {
    this.styleMap = styleMap;
  }

  public Boolean getBoFilteredListActive() {
    return boFilteredListActive;
  }

  public void setBoFilteredListActive(Boolean boFilteredListActive) {
    this.boFilteredListActive = boFilteredListActive;
  }

  public FilteredList getFilteredList() {
    if (filteredList == null) {
      setItemsAsFilteredList(new ArrayList());
    }
    return filteredList;
  }

  public FilteredList<EntClazz> getFilteredListGen() {
    if (filteredList == null) {
      setItemsAsFilteredList(new ArrayList());
    }
    return filteredList;
  }


  public void addAllItemsFi(Collection<? extends EntClazz> c) {
    getFiSourceList().addAll(c);
    eventsAfterTableViewDataChange();
  }

  public void addAllItemsFi(EntClazz... c) {
    getFiSourceList().addAll(c);
    eventsAfterTableViewDataChange();
  }

  public void addAllItemsFi(int index, EntClazz c) {
    getFiSourceList().addAll(index, c);
    eventsAfterTableViewDataChange();
  }

  public void addItemFi(EntClazz c) {
    getFiSourceList().add(c);
    eventsAfterTableViewDataChange();
  }

  public void addItemFi(int index, EntClazz c) {
    getFiSourceList().add(index, c);
    eventsAfterTableViewDataChange();
  }

  public void removeItemFi(int index) {
    getFiSourceList().remove(index);
    eventsAfterTableViewDataChange();
  }

  public void removeItemFi(int from, int to) {
    getFiSourceList().remove(from, to);
    eventsAfterTableViewDataChange();
  }

  public void removeItemFi(EntClazz entity) {
    getFiSourceList().remove(entity);
    eventsAfterTableViewDataChange();
    //updateSummary(); 1-12-22 commented
    //getItems().remove(entity); // filterd listelerde olmuyor, unsupported action hatası veriyor
  }

  public Boolean removeItemFiByCandId(EntClazz entity) {

    for (Iterator<EntClazz> iterator = getFiSourceList().iterator(); iterator.hasNext(); ) {
      EntClazz next = iterator.next();

      Object candId = FiReflection.getCandId(next, getEntityClass());
      Object candId2 = FiReflection.getCandId(entity, getEntityClass());

      if (candId == null || candId2 == null) {
        continue;
      }

      if (candId.equals(candId2)) {
        iterator.remove();
        eventsAfterTableViewDataChange();
        return true;
      }

    }
    return false;
  }

  public Boolean removeItemFiById(EntClazz entity) {

    for (Iterator<EntClazz> iterator = getFiSourceList().iterator(); iterator.hasNext(); ) {
      EntClazz next = iterator.next();

      Object candId = FiReflection.getIdValue(next, getEntityClass());
      Object candId2 = FiReflection.getIdValue(entity, getEntityClass());

      if (candId == null || candId2 == null) {
        continue;
      }

      if (candId.equals(candId2)) {
        iterator.remove();
        eventsAfterTableViewDataChange();
        return true;
      }

    }
    return false;
  }

  public void removeAllItemsFi(Collection<?> c) {
    getFiSourceList().removeAll(c);
    eventsAfterTableViewDataChange();
  }

  public void removeAllItemsFi(EntClazz... c) {
    getFiSourceList().removeAll(c);
    eventsAfterTableViewDataChange();
  }

  /**
   * fnFindEqualItemFromList ilk argünman keye karşılık gelen kısmi tablo datası, ikincisi obje yani entity yeni gelen entitydir, bu kısmi tablo datasının içersinden eşit bulunup , işlem yapılır ve bulunmuşsa true, bulunmamışsa false gönderilir.
   *
   * @param listData
   * @param fnKeySelection
   * @param fnFindEqualItemFromList
   * @param updateCalculationColumns
   * @param <KeyClazz>
   */
  // keye göre birden fazla eleman düşüyorsa
  public <KeyClazz> void appendTableDataForKeyToMulti(List<EntClazz> listData, Function<EntClazz, KeyClazz> fnKeySelection, BiFunction<List<EntClazz>, EntClazz, Boolean> fnFindEqualItemFromList, Consumer<List<EntClazz>> updateCalculationColumns) {

    ObservableList<EntClazz> tableData = getItemsSourceAllFi();
    List<EntClazz> listEklenecek = new ArrayList<>();

    if (tableData.size() > 0) {

      Map<KeyClazz, List<EntClazz>> mapEvrakSiraToListChh = FiCollection.listToMapMulti(tableData, fnKeySelection);

      for (EntClazz newItem : listData) {

        List<EntClazz> listPortionTableData = mapEvrakSiraToListChh.getOrDefault(fnKeySelection.apply(newItem), null);

        Boolean found = false;
        if (listPortionTableData != null) {
          found = fnFindEqualItemFromList.apply(listPortionTableData, newItem);
        }

        // null da bulunmamış kabul edildi.
        if (FiBool.isFalseOrNull(found)) {
          listEklenecek.add(newItem);
        }
      }

      if (listEklenecek.size() > 0) {
        Platform.runLater(() -> {
          //Loghelper.debug(getClass(), "Yeni Itemlar Veriler Ekleniyor");
          addAllItemsFi(listEklenecek);
          refreshTableFiAsyn();
        });

      }

      Platform.runLater(() -> {
        updateCalculationColumns.accept(getItemsSourceAllFi());
        refreshTableFiAsyn();
      });


    } else { // tabloda data yok, yeni ekleniyor
      Platform.runLater(() -> {
        updateCalculationColumns.accept(listData);
        setItemsAsFilteredList(listData);
      });
    }

    eventsAfterTableViewDataChange();
  }

  /**
   * appendTableDataForKeyToSingle Entity
   * <p>
   * keye göre tek eleman düşüyorsa
   *
   * @param listData
   * @param fnKeySelection                    Neye göre arama yapıp eşit objeyi bulacak (tablodaki primary key gibi)
   * @param fnWorksForAppendingOfEqualObjects prm1.EntClazz Tablodaki kayıt , prm2 EntClazz (yeni kayıt) tablodaki kayıt ile birleştirilecek, buna göre tablodaki kayıt güncellenir
   * @param fnWorksAfterAllAppending          Birleştirme işlemi bittikten sonra yapılacak işlemler
   * @param <KeyClazz>                        Tekil alanın türü - birleştirme yapılırken kontrol edilecek alan
   */
  public <KeyClazz> void appendTableDataForKeyToSingle(Collection<EntClazz> listData, Function<EntClazz, KeyClazz> fnKeySelection, BiConsumer<EntClazz, EntClazz> fnWorksForAppendingOfEqualObjects, Consumer<Collection<EntClazz>> fnWorksAfterAllAppending) {

    ObservableList<EntClazz> tableData = getItemsSourceAllFi();
    List<EntClazz> listEklenecek = new ArrayList<>();
    if (!tableData.isEmpty()) {
      Map<KeyClazz, EntClazz> mapKeyToEntity = FiCollection.listToMapSingle(tableData, fnKeySelection);

      for (EntClazz newItem : listData) {
        EntClazz entityFromTable = mapKeyToEntity.getOrDefault(fnKeySelection.apply(newItem), null);
        boolean found = false;

        if (entityFromTable != null) {
          fnWorksForAppendingOfEqualObjects.accept(entityFromTable, newItem);
          found = true;
        }

        if (!found) {
          listEklenecek.add(newItem);
        }
      }
      if (!listEklenecek.isEmpty()) {
        Platform.runLater(() -> {
          //Loghelper.debug(getClass(), "Yeni Itemlar Veriler Ekleniyor");
          addAllItemsFi(listEklenecek);
          refreshTableFiAsyn();
        });
      }

      Platform.runLater(() -> {
        if (fnWorksAfterAllAppending != null) {
          fnWorksAfterAllAppending.accept(getItemsSourceAllFi());
          refreshTableFiAsyn();
        }
      });

    } else { // tabloda data yok, yeni ekleniyor
      Platform.runLater(() -> {
        fnWorksAfterAllAppending.accept(listData);
        setItemsAsFilteredCollection(listData);
      });
    }
    eventsAfterTableViewDataChange();
  }

  private void setFilteredListFi(FilteredList<EntClazz> filteredList) {
    this.filteredList = filteredList;
  }

  public Boolean getEnableLocalFilterEditorNtn() {
    // URMARK sonucları incelenmeli
    // default true yapıldı 2026-10-13
    if (this.boEnableLocalFilterEditor == null) return true;
    return boEnableLocalFilterEditor;
  }

  public void setBoEnableLocalFilterEditor(Boolean boEnableLocalFilterEditor) {
    this.boEnableLocalFilterEditor = boEnableLocalFilterEditor;
  }

  public Boolean getEnableRemoteFilterEditorNtn() {
    if (this.boEnableRemoteFilterEditor == null) return false;
    return boEnableRemoteFilterEditor;
  }

  public void setBoEnableRemoteFilterEditor(Boolean boEnableRemoteFilterEditor) {
    this.boEnableRemoteFilterEditor = boEnableRemoteFilterEditor;
  }

  public static void autoFilterEventToAllCol(List<? extends IFiCol> listCol, EventHandler<KeyEvent> eventFilter) {
    for (int i = 0; i < listCol.size(); i++) {
      IFiCol tableCol = listCol.get(i);
      tableCol.setColFilterKeyEvent(eventFilter);
    }
  }

  public FnResult excelOpen(String appDir, String fileName) {
    return excelOpen(appDir, fileName, false);
  }

  public FnResult excelOpen(String appDir, String fileName, Boolean performanceEnabled) {
    String fullPath = appDir + "\\" + fileName;
    FnResult result = FnResult.genInstance();
    Path pathEntegre = Paths.get(appDir);

    if (!Files.exists(pathEntegre)) {
      new File(pathEntegre.toString()).mkdirs();
    }

    FiExcel2.genInstance().writeFxTableViewToExcelWithHeader2(this, Paths.get(fullPath), null, null, performanceEnabled);

    File fileResult = new File(fullPath);

    if (fileResult != null) {
      FiExcel2.openExcelFileWithApp(fileResult);
      return result.buildResult(true);
    } else {
      FxDialogShow.showModalWarningAlert("Dosya Oluşturulamadı.Sistem Yöneticinize Başvurun.");
      return result.buildResult(false);
    }

  }

  @FiDraft
  public MigPane pagingPane() {
    MigPane migPane = new MigPane();
    return null;
  }

  public void scrollToLastForFilteredList() {
    final int size = getFilteredList().getSource().size();
    scrollTo(size - 1);
//		getFilteredList().getSource().addListener((ListChangeListener<S>) (c -> {
//			c.next();
//			final int size = getFilteredList().getSource().size();
//			if (size > 0) {
//				scrollTo(size - 1);
//			}
//		}));
  }

  public void initFilteredListIfNull() {
    if (getFilteredList() == null) {
      setItemsAsFilteredList(new ArrayList());
    }
  }

  public void setPredFilterExtra(Predicate predFilterExtra) {
    if (predFilterExtra == null) {
      setPredFilterExtraList(null);
    } else {
      setPredFilterExtraList(Arrays.asList(predFilterExtra));
    }
  }

  private void setPredFilterExtraList(List<Predicate> predFilterExtraList) {
    this.predFilterExtraList = predFilterExtraList;
    executeFiltersLocalAndExtra();
  }

  public void appendToPredFilterExtraList(Predicate predFilterToAdd) {
    if (!getPredFilterExtraListInit().contains(predFilterToAdd)) {
      getPredFilterExtraListInit().add(predFilterToAdd);
      executeFiltersLocalAndExtra();
    }
  }

  public void removeFromPredFilterExtraList(Predicate predicateToRemove) {
    if (getPredFilterExtraListInit().contains(predicateToRemove)) {
      getPredFilterExtraListInit().remove(predicateToRemove);
      executeFiltersLocalAndExtra();
    }
  }

  public void removeAllFromPredFilterExtraList() {
    setPredFilterExtra(null);
    executeFiltersLocalAndExtra();
  }

  public void executeFiltersLocalAndExtra() {
    getFilteredList().setPredicate(getFilterPredicatesAll());
    eventsAfterTableViewDataChange();
  }

  /**
   * UBOM Local filtreleme için tüm predicateler birleştirilir
   * <p>
   * getPredFilterLocal + getPredFilterRemoteDb + getPredFilterExtraList
   *
   * @return
   */
  private Predicate getFilterPredicatesAll() {
    Predicate predAll = ent -> true;
    // lokal filtrelemeler, filtre editorune giriş yapılan verilerle yapılan
    if (getPredFilterLocal() != null) predAll = predAll.and(getPredFilterLocal());
    // harici modülden,dışarıdan eklenen filtreler
    if (getPredFilterSpec1() != null) predAll = predAll.and(getPredFilterSpec1());
    //Loghelperr.getInstance(getClass()).debug("Size Filter Out : "+ getListPredFilterExtra().size());
    for (Predicate predItem : getPredFilterExtraListInit()) {
      predAll = predAll.and(predItem);
    }
    return predAll;
  }

  private void eventsAfterTableViewDataChange() {

    Platform.runLater(() -> {
      if (getBoConfigAutoScrollToLastNtn()) scrollToLastForFilteredList();
    });

    updateSummary();
    updateStatusBar();
    if (getBtnPagePrev() != null) updatePageToolbarComps();

    for (FxTableCol2 fxTableCol2 : getListFxTableCol()) {
      if (fxTableCol2.getRefFiCol() != null && fxTableCol2.getRefFiCol().getFnColCellManualChanged() != null) {
        fxTableCol2.getRefFiCol().getFnColCellManualChanged().accept(null);
      }
    }


  }

  private void setPredFilterLocalThenUpdate(Predicate predFilterLocal) {
    this.predFilterLocal = predFilterLocal;
    //setListpredFilterIn(Arrays.asList(predFilterLocal));
    executeFiltersLocalAndExtra();
  }

  public void removeFxTableCol(FxTableColDep fxTableColDep) {
    getColumns().remove(fxTableColDep);
    getListFxTableCol().remove(fxTableColDep);
  }

  public void removeFiColByFxTableCol2(FiCol fiCol) {
    if (fiCol.getFxTableCol2() != null) {
      getColumns().remove(fiCol.getFxTableCol2());
      getListFxTableCol().remove(fiCol.getFxTableCol2());
    }
  }

  public void removeFiColById(FiCol fiCol) {

    TableColumn tableColumn = getColumnByFieldName1(fiCol.getFcTxFieldName());

    if (tableColumn != null) {
      getColumns().remove(tableColumn);

      if (tableColumn instanceof FxTableCol2) {
        Loghelper.get(getClass()).debug("FxTableCol2 instance");
        getListFxTableCol().remove(tableColumn);
      } else {
        //Loghelper.get(getClass()).debug("TableCol FxTableCol2 instance degil !!!");
      }

    }

  }

  public void removeFxTableCol(FxTableCol2 fxTableCol) {
    getColumns().remove(fxTableCol);
    getListFxTableCol().remove(fxTableCol);
  }

  @Override
  public String getFxId() {
    return fxId;
  }

  public String getFxIdNtn() {
    if (fxId == null) {
      return "";
    }
    return fxId;
  }

  @Override
  public void setFxId(String fxId) {
    this.fxId = fxId;
  }

  public EventHandler<KeyEvent> getColRemoteFilterEnterEvent() {
    return colRemoteFilterEnterEvent;
  }

  public void setColRemoteFilterEnterEvent(EventHandler<KeyEvent> colRemoteFilterEnterEvent) {
    this.colRemoteFilterEnterEvent = colRemoteFilterEnterEvent;
  }

  public Boolean getEnableSummaryHeaderNtn() {
    if (boEnableSummaryHeader == null) return false;
    return boEnableSummaryHeader;
  }

  public Boolean getBoEnableSummaryHeader() {
    return boEnableSummaryHeader;
  }

  public void setBoEnableSummaryHeader(Boolean value) {
    this.boEnableSummaryHeader = value;
    activateHeaderSummary();
  }

  private void activateHeaderSummary() {
    getListFxTableCol().forEach(fxTableCol -> {
      if (getEnableSummaryHeaderNtn()) setupHeaderSummaryNode(fxTableCol);
    });
  }

  /**
   * TableRow ile Entity ulaşmak için
   * <br>TableRow row = (TableRow) event.getSource();
   * <br>Entity myEntity = (Entity) row.getItem();
   * <p>
   */
  public Boolean getBoConfigAutoScrollToLastNtn() {
    if (boConfigAutoScrollToLast == null) return false;
    return boConfigAutoScrollToLast;
  }

  public void setBoConfigAutoScrollToLast(Boolean boConfigAutoScrollToLast) {
    this.boConfigAutoScrollToLast = boConfigAutoScrollToLast;
  }

  @SuppressWarnings("rawtypes")
  private void copySelectionToClipboard() {

    final Set<Integer> rows = new TreeSet<>();
    for (final TablePosition tablePosition : getSelectionModel().getSelectedCells()) {
      rows.add(tablePosition.getRow());
    }

    final StringBuilder strb = new StringBuilder();
    boolean firstRow = true;

    for (final Integer row : rows) {
      if (!firstRow) {
        strb.append('\n');
      }
      firstRow = false;
      boolean firstCol = true;
      for (final TableColumn<?, ?> column : getColumns()) {
        if (!firstCol) {
          strb.append('\t');
        }
        firstCol = false;
        final Object cellData = column.getCellData(row);
        strb.append(cellData == null ? "" : cellData.toString());
      }
    }

    final ClipboardContent clipboardContent = new ClipboardContent();
    clipboardContent.putString(strb.toString());
    Clipboard.getSystemClipboard().setContent(clipboardContent);

  }

  /**
   * Get table selection and copy it to the clipboard.
   */
  public void copySelectionToClipboardV2() {

    StringBuilder sbClipboardText = new StringBuilder();

    ObservableList<TablePosition> positionList = getSelectionModel().getSelectedCells();

    int prevRow = -1;

    for (TablePosition position : positionList) {

      int row = position.getRow();
      int col = position.getColumn();

      if (col < 0) continue;

      // determine whether we advance in a row (tab) or a column
      // (newline).
      if (prevRow == row) {
        sbClipboardText.append('\t');
      } else if (prevRow != -1) {
        sbClipboardText.append('\n');
      }

      // create string from cell
      String text = "";

      // Exception in thread "JavaFX Application Thread" java.lang.ArrayIndexOutOfBoundsException: -1
      Object observableValue = (Object) getColumns().get(col).getCellObservableValue(row);

      // null-check: provide empty string for nulls
      if (observableValue == null) {
        text = "";
      } else if (observableValue instanceof DoubleProperty) { // TODO: handle boolean etc

        text = NumberFormat.getNumberInstance().format(((DoubleProperty) observableValue).get());

      } else if (observableValue instanceof IntegerProperty) {

        text = NumberFormat.getNumberInstance().format(((IntegerProperty) observableValue).get());

      } else if (observableValue instanceof StringProperty) {

        text = ((StringProperty) observableValue).get();

      } else { // observableValue!=null and instanceof Something
        //System.out.println("Unsupported observable value: " + observableValue);

        Object value = ((ObjectProperty) observableValue).getValue();
        if (value != null) {
          text = value.toString();
        } else {
          text = "";
        }

      }
      // add new item to clipboard
      sbClipboardText.append(text);
      // remember previous
      prevRow = row;
    }

    // create clipboard content
    final ClipboardContent clipboardContent = new ClipboardContent();
    clipboardContent.putString(sbClipboardText.toString());

    // set clipboard content
    Clipboard.getSystemClipboard().setContent(clipboardContent);
  }

  public void copySelectionToClipboardV3() {

    StringBuilder sbClipboardText = new StringBuilder();

    ObservableList<TablePosition> positionList = getSelectionModel().getSelectedCells();

    int prevRow = -1;

    for (TablePosition position : positionList) {

      int row = position.getRow();
      int col = position.getColumn();

      if (col < 0) continue;

      // determine whether we advance in a row (tab) or a column
      // (newline).
      if (prevRow == row) {
        sbClipboardText.append('\t');
      } else if (prevRow != -1) {
        sbClipboardText.append('\n');
      }

      // create string from cell
      String text = "";

      // Exception in thread "JavaFX Application Thread" java.lang.ArrayIndexOutOfBoundsException: -1
      Object observableValue = (Object) getColumns().get(col).getCellObservableValue(row);

      // null-check: provide empty string for nulls
      if (observableValue == null) {
        text = "";
      } else if (observableValue instanceof DoubleProperty) { // TODO: handle boolean etc

        text = NumberFormat.getNumberInstance().format(((DoubleProperty) observableValue).get());

      } else if (observableValue instanceof IntegerProperty) {

        text = NumberFormat.getNumberInstance().format(((IntegerProperty) observableValue).get());

      } else if (observableValue instanceof StringProperty) {

        text = ((StringProperty) observableValue).get();

      } else { // observableValue!=null and instanceof Something
        //System.out.println("Unsupported observable value: " + observableValue);

        Object value = ((ObjectProperty) observableValue).getValue();
        if (value != null) {
          text = value.toString();
        } else {
          text = "";
        }

      }
      // add new item to clipboard
      sbClipboardText.append(text);
      // remember previous
      prevRow = row;
    }

    // create clipboard content
    final ClipboardContent clipboardContent = new ClipboardContent();
    clipboardContent.putString(sbClipboardText.toString());

    // set clipboard content
    Clipboard.getSystemClipboard().setContent(clipboardContent);
  }

  public void setupCopySelectionToClipboard() {

    final KeyCodeCombination keyCtrlAndC = new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_ANY);

    addEventHandler(KeyEvent.KEY_RELEASED, event -> {
      if (keyCtrlAndC.match(event)) { // || event.getCode() == KeyCode.ESCAPE
        //Loghelperr.getInstance(getClass()).debug("copy c pressed");
        copySelectionToClipboardV2();
      }
    });

  }


  /**
   * Enter veya Double Click ile Seç ve Kapat
   *
   * @param iFxTableSelectionCont
   */
  public void activateExtensionFxTableSelectAndClose(IFxTableSelectionCont iFxTableSelectionCont) {

    setOnKeyReleased(event -> {
      if (event.getCode() == KeyCode.ENTER) {
        extensionSelectAndClose(iFxTableSelectionCont);
      }

      //default olarak eklendi
//			if (event.getCode() == KeyCode.DOWN) {
//				Platform.runLater(() -> {
//					requestFocus();
//				});
//			}

    });

    onRowDoubleClickEventFi(tableRow -> {
      extensionSelectAndClose(iFxTableSelectionCont);
    });
  }

  public void extensionSelectAndClose(IFxTableSelectionCont iFxTableSelectionCont) {
    Object selectedItem = getSelectionModel().getSelectedItem();
    if (selectedItem == null) return;

    iFxTableSelectionCont.setCrudEntitySelected(selectedItem);
    iFxTableSelectionCont.setCloseReason("done");
    iFxTableSelectionCont.getFxStageInit().close();
  }

  // Getter and Setters

  public Map<FiFxTableRowActions, Consumer<TableRow>> getMapTableRowEventsInitSetup() {
    if (this.mapTableRowEvents == null) {
      setupRowFactory();
    }
    return mapTableRowEvents;
  }

  public Map<FiFxTableRowActions, Consumer<TableRow>> getMapTableRowEvents() {
    return mapTableRowEvents;
  }

  public Map<FiFxTableRowActions, Consumer<EntClazz>> getMapTableRowEventsByEntity() {
    if (this.mapTableRowEventsByEntity == null) {
      setupRowFactory();
    }
    return mapTableRowEventsByEntity;
  }

  public FxTableMigV2 getFxTableMig() {
    return fxTableMig;
  }

  public void setFxTableMig(FxTableMigV2 fxTableMig) {
    this.fxTableMig = fxTableMig;
  }

  public Class<EntClazz> getEntityClass() {
    if (entityClass == null) {
      //setAutoClass(); // hata veriyor tip belirlenmemişse
    }
    return entityClass;
  }

  public Class<EntClazz> getEntityClassAuto() {
    if (entityClass == null) {
      setAutoClass(); // hata veriyor tip belirlenmemişse
    }
    return entityClass;
  }

  public void setEntityClass(Class<EntClazz> entityClass) {
    this.entityClass = entityClass;
  }

  public List<Predicate> getPredFilterExtraListInit() {
    if (predFilterExtraList == null) {
      predFilterExtraList = new ArrayList<>();
    }
    return predFilterExtraList;
  }


  public Predicate getPredFilterLocal() {
    return predFilterLocal;
  }

  public Predicate getPredFilterSpec1() {
    return predFilterSpec1;
  }

  public void setPredFilterSpec1(Predicate predFilterSpec1) {
    this.predFilterSpec1 = predFilterSpec1;
    activateFilters();
  }

  public boolean isPropHeaderChange() {
    return propHeaderChange.get();
  }

  public BooleanProperty propHeaderChangeProperty() {
    return propHeaderChange;
  }

  public void setPropHeaderChange(boolean propHeaderChange) {
    this.propHeaderChange.set(propHeaderChange);
  }


  public EventHandler<KeyEvent> getColFilterNodeKeyDownEventInit() {
    if (colFilterNodeKeyDownEvent == null) {
      EventHandler<KeyEvent> customKeyEvent = keyEvent -> {
        if (keyEvent.getCode() == KeyCode.DOWN) {
          //Platform.runLater(() -> {
          requestFocus();
          //});
        }
      };
      colFilterNodeKeyDownEvent = customKeyEvent;
    }
    return colFilterNodeKeyDownEvent;
  }

  public void setColFilterNodeKeyDownEvent(EventHandler<KeyEvent> colFilterNodeKeyDownEvent) {
    this.colFilterNodeKeyDownEvent = colFilterNodeKeyDownEvent;
  }

  private EventHandler<KeyEvent> getColFilterNodeEnterEventWrapper() {

    if (colFilterNodeEnterEventWrapper == null) {
      colFilterNodeEnterEventWrapper = (keyEvent) -> {

        if (keyEvent.getCode() == KeyCode.ENTER) {

          if (getColRemoteFilterEnterEvent() != null) {
            Fkb fkbFilter = getHeaderFilterAsFkb();

            FiListString flsFilterFieldsFull = fkbFilter.getFullKeys();

            boolean boExistRemoteFilterableCol = false;

            if (!flsFilterFieldsFull.isEmpty()) {

              FicList fiCols = new FicList(getFiColList());

              for (String key : flsFilterFieldsFull) {
                FiCol fiCol = fiCols.getFiColByField(key);

                if (fiCol == null) continue;

                if (FiBool.isNullOrTrue(fiCol.getBoFilterableRemote())) {
                  boExistRemoteFilterableCol = true;
                }
              }
            }

            if (!boExistRemoteFilterableCol && !flsFilterFieldsFull.isEmpty()) {
              getFiLblFooterMessage().setText("Bu sütun henüz veri çekimine müsait değil");
              return;
            }

            //sayfalamayı reset eder (1 sayfaya getirir)
            updatePageSystemBeforeRemoteFilter();
            getColRemoteFilterEnterEvent().handle(keyEvent);
          }
        }
      };
    }
    return colFilterNodeEnterEventWrapper;
  }


  public void activatePageToolbar() {

    if (getFxTableMig() == null || FiBool.isTrue(getBoPagingInitialized())) {
      return;
    }

    setBoPagingInitialized(true);
    btnPageBegin = new FxButton("<<");
    lblPageNoIndex = new FxLabel("");
    btnPagePrev = new FxButton("<");
    btnPageForward = new FxButton(">");
    btnPageBegin.setToolTipTextFi("Başa Dön");
    btnPageEnd = new FxButton(">>");

    FxComboBoxObj cmbPageSize = new FxComboBoxObj();
    cmbPageSize.setObjValue(30);
    cmbPageSize.addComboItem("30", 30);
    cmbPageSize.addComboItem("100", 100);
    cmbPageSize.addComboItem("500", 500);
    cmbPageSize.addComboItem("1000", 1000);
    cmbPageSize.addComboItem("2000", 2000);
    cmbPageSize.addComboItem("5000", 5000);
    cmbPageSize.addComboItem("10000", 10000);
    cmbPageSize.addComboItem("50000", 50000);

    cmbPageSize.setSelectedItemByObjValueFi();

    cmbPageSize.trigSelectedItemListenerFi((observable, oldValue, newValue) -> {
      if (newValue != null && newValue.getValue() instanceof Integer) {
        setLnPageSizeAndLnCurrentPageNo((Integer) newValue.getValue(), 1);
        //if (getFnPageChanged() != null) getFnPageChanged().run();
      }
    });

    FxMigPane paneTableHeader = getFxTableMig().getMigTablePagingHeader();

    paneTableHeader.add(btnPageBegin);
    paneTableHeader.add(btnPagePrev);
    paneTableHeader.add(lblPageNoIndex);
    paneTableHeader.add(btnPageForward);
    paneTableHeader.add(btnPageEnd);
    paneTableHeader.add(cmbPageSize);

    //setLnPageNo(1);
    //if (getLnPageSize()==null) {setLnPageSize(30);}

    updatePageToolbarComps();

    // Page 1 : 1-20 : 1 + 20 -1 = 20 lastIndex
    // Page 2 : 21-40 : 21 + 20 - 1 = 40 lastIndex
    // 21 + 20 = 41

    btnPageBegin.setOnAction(event -> {
      //setLnPageStartIndex(1); // 21-20 = 1
      setLnCurrentPageNoAndPageStartIndex(1);
      updatePageToolbarComps();
      if (getFnPageChanged() != null) getFnPageChanged().run();
      if (getFnPageAction() != null)
        getFnPageAction().accept(getLnPageStartIndexInit(), getLnPageStartIndexInit() + getLnPageSizeInit() - 1);
    });

    btnPagePrev.setOnAction(event -> {
      if (getLnCurrentPageNoInit() == 1) return;
      if (getLnCurrentPageNoInit() > 1) {
        setLnCurrentPageNoAndPageStartIndex(getLnCurrentPageNoInit() - 1);
        updatePageToolbarComps();
        if (getFnPageAction() != null)
          getFnPageAction().accept(getLnPageStartIndexInit(), getLnPageStartIndexInit() + getLnPageSizeInit() - 1);
        if (getFnPageChanged() != null) getFnPageChanged().run();
      }
    });

    btnPageForward.setOnAction(event -> {
      if (getLnCurrentPageNoInit() < calcLnLastPageNo()) {
        setLnCurrentPageNoAndPageStartIndex(getLnCurrentPageNoInit() + 1);
        updatePageToolbarComps();
        if (getFnPageChanged() != null) getFnPageChanged().run();
        if (getFnPageAction() != null)
          getFnPageAction().accept(getLnPageStartIndexInit(), getLnPageStartIndexInit() + getLnPageSizeInit() - 1);
      }
    });

    btnPageEnd.setOnAction(event -> {
      //lnPageNo = (getLnTotalSize() / getLnPageSize()) + 1;
      if (FiObjects.equals(getLnCurrentPageNoInit(), calcLnLastPageNo())) return;

      setLnCurrentPageNoAndPageStartIndex(calcLnLastPageNo());
      //getFnPageAction().accept((lnPageNo - 1) * getLnPageSize() + 1, lnPageNo * lnPageSize);
      updatePageToolbarComps();
      if (getFnPageChanged() != null) getFnPageChanged().run();
      if (getFnPageAction() != null)
        getFnPageAction().accept(getLnPageStartIndexInit(), getLnPageStartIndexInit() + getLnPageSizeInit() - 1);
    });


  }

//  public void activateExtraFiltreButton() {
//
//    FxTableMigV2 tableMig = getFxTableMig();
//
//    if (tableMig == null) {
//      Loghelper.get(getClass()).debug("activateExtraFiltreButton fxTableMig null !!!");
//      return;
//    }
//
//    if (getBtnExtraFilter() != null) {
//      return;
//    }
//
//    btnExtraFilter = new FxButton("Tablo Kriterler");
//
//    btnExtraFilter.setOnAction(event -> {
//
//      FxWindowFormCont emmFormWindowCont = new FxWindowFormCont(null);
//      emmFormWindowCont.initCont();
//      emmFormWindowCont.addCrudSaveButtonAndAction();
//
//      emmFormWindowCont.getFormMain().setListFormElements(ficsFormElemsHeaderFilterExtra);
//
//      // daha önceden girilen form değerleri yüklenir
//      if (getFkbHeaderFilterExtra() != null) {
//        emmFormWindowCont.getFormMain().setRefFormFkb(getFkbHeaderFilterExtra());
//      }
//
//      emmFormWindowCont.getFormMain().initCont();
//      //emmFormWindowCont.getFormMain().setFormTypeSelected(FormType.PlainFormV1);
//
//      emmFormWindowCont.setFnSaveClose(() -> {
//        Fkb formAsFkb = emmFormWindowCont.getFormMain().getFormAsFkbNotNullKeys();
//        //formAsFkb.logParams();
//        setFkbHeaderFilterExtra(formAsFkb);
//        return Fdr.bui(true);
//      });
//
//      emmFormWindowCont.openAsNonModal();
//
//      if (emmFormWindowCont.checkClosedWithDone()) {
//        if (getiFxTableInfc() != null) {
//          getiFxTableInfc().pullTableData();
//        }
//      }
//
//    });
//
//    getFxTableMig().getMigTablePagingHeader().add(btnExtraFilter);
//
//  }

  /**
   * RemoteFilter çalışmazdan önce Sayfalama güncellenmesi gereken işlemler
   */
  private void updatePageSystemBeforeRemoteFilter() {
    setLnCurrentPageNoAndPageStartIndex(1);
    updatePageToolbarComps();
  }

  /**
   * Baş,Son Sayfa disabled durumunu günceller
   * <p>
   * İleri,Geri tuşlarının tooltiplerini günceller
   */
  public void updatePageToolbarComps() {

    if (getBtnPageForward() == null) return;

    Platform.runLater(() -> {

      Integer pageCurrent = getLnCurrentPageNoInit();
      //String txPageForwardTooltip = String.valueOf(pageCurrent + 1); // 1/20 =0.1+1 =1+1 =2

      //getBtnPageForward().setFiSimpleTooltip(txPageForwardTooltip);
      getLblPageNoIndex().setText(pageCurrent.toString() + "/" + calcLnLastPageNo().toString());

      //Loghelper.debug(getClass(), "LnPageStartIndex :"+ getLnPageStartIndex());

      // İlk Sayfada Prev ve Begin Disable olur
      if (getLnPageStartIndexInit() == 1) {
        getBtnPagePrev().setDisable(true);
        //getBtnPagePrev().setFiSimpleTooltip("");
        getBtnPageBegin().setDisable(true);
      } else {
        getBtnPagePrev().setDisable(false);
        //String pagePrev = String.valueOf(pageCurrent - 1);
        //getBtnPagePrev().setFiSimpleTooltip(pagePrev);
        getBtnPageBegin().setDisable(false);
      }

      // Loghelper.debug(getClass(), "Page Start Index:" + getLnPageStartIndex().toString());

      // Son sayfada ise PageForward,PageEnd Disable yapılır
      if (FiObjects.equals(getLnCurrentPageNoInit(), calcLnLastPageNo())) {
        getBtnPageForward().setDisable(true);
        getBtnPageEnd().setDisable(true);
      } else {
        getBtnPageForward().setDisable(false);
        getBtnPageEnd().setDisable(false);
      }

    });

  }

  public String getHeaderFilterNodeStyleClass() {
    //headerFilterNodeStyleClass
    return "tblHeaderFilter";
  }

  public String getHeaderSummaryClass() {
    return "tblHeaderSummary";
  }

  public FxButton getBtnPageBegin() {
    return btnPageBegin;
  }

  public FxButton getBtnPagePrev() {
    return btnPagePrev;
  }

  public FxButton getBtnPageForward() {
    return btnPageForward;
  }

  public Integer getLnPageSizeInit() {
    if (lnPageSize == null) {
      lnPageSize = 30;
    }
    return lnPageSize;
  }

//    public Integer calcLnPageCurrentNo() {
//        return (getLnPageStartIndexInit() - 1) / getLnPageSizeInit() + 1; // (21 sayfa) -1=20/20pagesize=1+1 = 2 sayfa
//    }

  public Integer calcLnLastPageNo() {
    // Total
    // Total Size : 20 -> 19 / 20 + 1= 0.9 , 19 / 20
    if (getLnTotalSize() == 0) return 1;
    return Math.floorDiv((getLnTotalSize() - 1), getLnPageSizeInit()) + 1;
  }

//    public Integer calcLnLastPageNoV1() {
//        return (getLnTotalSize() - 1) / getLnPageSizeInit() + 1;
//    }

  public Integer calcLnPageLastIndex() {
    // 1 -> 1+20-1=20
    // return getLnPageStartIndexInit() +  getLnPageSizeInit() - 1;
    // 1 -> 20 , 2-> 40
    //return getLnCurrentPageNoInit() * getLnPageSizeInit();
    return getLnPageStartIndexInit() + getLnPageSizeInit() - 1;
  }

  public void setLnPageSize(Integer lnPageSize) {
    this.lnPageSize = lnPageSize;
  }

  @Deprecated
  public BiConsumer<Integer, Integer> getFnPageAction() {
    return fnPageAction;
  }

  @Deprecated
  public void setFnPageAction(BiConsumer<Integer, Integer> fnPageAction) {
    this.fnPageAction = fnPageAction;
  }

  public Integer getLnTotalSize() {
    if (lnTotalSize == null) {
      lnTotalSize = getLnPageSizeInit();
    }
    return lnTotalSize;
  }

  public void setLnTotalSize(Integer lnTotalSize) {
    this.lnTotalSize = lnTotalSize;
    updatePageToolbarComps();
  }

  public Integer getLnPageStartIndexInit() {
    if (lnPageStartIndex == null) {
      lnPageStartIndex = 1;
    }
    return lnPageStartIndex;
  }

  public void setLnPageStartIndex(Integer lnPageStartIndex) {
    this.lnPageStartIndex = lnPageStartIndex;
    //updatePageToolbar();
  }

  public void setLnPageStartIndexWithUpdatePageToolbar(Integer lnPageStartIndex) {
    this.lnPageStartIndex = lnPageStartIndex;
    updatePageToolbarComps();
  }


  public FxLabel getLblPageNoIndex() {
    return lblPageNoIndex;
  }

  public void configColSelection(FiCol fiCol) {

//		fiCol.buildFnEditorRenderer((o, node) -> {
//
//			FxCheckBox node1 = (FxCheckBox) node;
//			//Loghelper.get(getClass()).debug("Renderer işledi");
//
//			node1.selectedProperty().addListener((observable, oldValue, newValue) -> {
//				for (Consumer<List<EntClazz>> consumer : getListenerBoSecim()) {
//					consumer.accept(getItemsFiCheckedByBoolFieldAsList(fiCol.getFieldName()));
//				}
//			});
//		});

    fiCol.setFnColCellManualChanged(ent -> {
      for (Consumer<FiCol> consumer : getListenerBoSelection()) {
        consumer.accept(fiCol); //getItemsFiCheckedByBoolFieldAsList(fiCol.getFieldName()
      }
    });

  }

  public List<Consumer<FiCol>> getListenerBoSelection() {
    if (listenerBoSelection == null) {
      listenerBoSelection = new ArrayList<>();
    }
    return listenerBoSelection;
  }

  public void setListenerBoSelection(List<Consumer<FiCol>> listenerBoSelection) {
    this.listenerBoSelection = listenerBoSelection;
  }

  //	private void setColFilterNodeEnterEventWrapper(EventHandler<KeyEvent> colFilterNodeEnterEventWrapper) {
  //this.colFilterNodeEnterEventWrapper = colFilterNodeEnterEventWrapper;
  //}


  public Runnable getFnSummaryChanged() {
    return fnSummaryChanged;
  }

  public void setFnSummaryChanged(Runnable fnSummaryChanged) {
    this.fnSummaryChanged = fnSummaryChanged;
  }

  public String getIdNtn() {
    return FiString.orEmpty(getId());
  }

  /**
   * setEnableLocalFilterEditor(true);
   * <p>
   * setEnableSummaryHeader(true);
   * <p>
   * addAllFiColsAuto(fiCols);
   *
   * @param fiCols
   */
  public void standardSetup1(List<FiCol> fiCols) {
    setBoEnableLocalFilterEditor(true);
    setBoEnableSummaryHeader(true);
    addAllFiColsAuto(fiCols);
  }

  public EntClazz getItemsCheckedOneItemWitWarn() {
    FilteredList<EntClazz> checkedByBoSelect = getItemsSourceCheckedCurrentFi();

    if (checkedByBoSelect.isEmpty()) {
      FxDialogShow.showPopWarn("Lütfen tablodan bir kayıdı seçiniz.");
      return null;
    } else if (checkedByBoSelect.size() > 1) {
      FxDialogShow.showPopWarn("Lütfen tablodan sadece bir kayıt seçiniz.");
      return null;
    }

    return checkedByBoSelect.get(0);
  }

  public EntClazz getItemsCheckedOneItem() {
    FilteredList<EntClazz> checkedByBoSelect = getItemsSourceCheckedCurrentFi();

    if (checkedByBoSelect.isEmpty()) {
      //FxDialogShow.showPopWarn("Lütfen tablodan bir kayıdı seçiniz.");
      return null;
    } else if (checkedByBoSelect.size() > 1) {
      //FxDialogShow.showPopWarn("Lütfen tablodan sadece bir kayıt seçiniz.");
      return null;
    }

    return checkedByBoSelect.get(0);
  }

  public EntClazz getItemsCheckedOneOrSelectedItemWitWarn() {
    FilteredList<EntClazz> checkedByBoSelect = getItemsSourceCheckedCurrentFi();

    if (checkedByBoSelect.isEmpty()) {

      if (getSelectedItemFiGen() != null) {
        return getSelectedItemFiGen();
      }

      FxDialogShow.showPopWarn("Lütfen tablodan bir kayıdı seçiniz.");
      return null;
    } else if (checkedByBoSelect.size() > 1) {
      FxDialogShow.showPopWarn("Lütfen tablodan sadece bir kayıt seçiniz.");
      return null;
    }

    return checkedByBoSelect.get(0);
  }

  public Runnable getFnPageChanged() {
    return fnPageChanged;
  }

  public void setFnPageChanged(Runnable fnPageChanged) {
    this.fnPageChanged = fnPageChanged;
  }

  public Boolean getBoPagingInitialized() {
    return boPagingInitialized;
  }

  private void setBoPagingInitialized(Boolean boPagingInitialized) {
    this.boPagingInitialized = boPagingInitialized;
  }

  public Integer getLnCurrentPageNoInit() {
    if (lnCurrentPageNo == null) {
      lnCurrentPageNo = 1;
    }
    return lnCurrentPageNo;
  }

  public void setLnCurrentPageNoAndPageStartIndex(Integer lnPageNo) {
    setLnCurrentPageNo(lnPageNo);
    // 1 -> 0*20+1=1 , 2->(2-1)*20+1=21
    setLnPageStartIndex((lnPageNo - 1) * getLnPageSizeInit() + 1);
  }

  /**
   * Ayrıca pageStartIndex'i de günceller.
   *
   * @param lnPageSize
   * @param lnPageNo
   */
  public void setLnPageSizeAndLnCurrentPageNo(Integer lnPageSize, Integer lnPageNo) {
    setLnPageSize(lnPageSize);
    setLnCurrentPageNoAndPageStartIndex(lnPageNo);
  }

  public void setLnCurrentPageNo(Integer lnCurrentPageNo) {
    this.lnCurrentPageNo = lnCurrentPageNo;
  }

  public FxButton getBtnPageEnd() {
    return btnPageEnd;
  }

  public Fkb getFkbHeaderFilterExtra() {
    return fkbHeaderFilterExtra;
  }

  public Fkb getFkbHeaderFilterExtraInit() {
    if (fkbHeaderFilterExtra == null) {
      fkbHeaderFilterExtra = new Fkb();
    }
    return fkbHeaderFilterExtra;
  }

  public void setFkbHeaderFilterExtra(Fkb fkbHeaderFilterExtra) {
    this.fkbHeaderFilterExtra = fkbHeaderFilterExtra;
  }

  public Boolean getBoFkbEnabled() {
    return boFkbEnabled;
  }

  public void setBoFkbEnabled(Boolean boFkbEnabled) {
    this.boFkbEnabled = boFkbEnabled;
  }

  public IFxTableCont getIfxTableCont() {
    return ifxTableCont;
  }

  /**
   * Table için Controller Metodlarını içeren interface (Örneğin pullTableData gibi)
   *
   * @param ifxTableCont
   */
  public void setIfxTableCont(IFxTableCont ifxTableCont) {
    this.ifxTableCont = ifxTableCont;
  }

  public FxButton getBtnExtraFilter() {
    return btnExtraFilter;
  }

  public void setBtnExtraFilter(FxButton btnExtraFilter) {
    this.btnExtraFilter = btnExtraFilter;
  }

  public void warnSelectItems() {
    Platform.runLater(() -> {
      FxDialogShow.showPopWarn("Lütfen tablodan seçim yapınız.");
    });
  }

  public void warnSelectValidItems() {
    Platform.runLater(() -> {
      FxDialogShow.showPopWarn("Lütfen tablodan geçerli kayıtlar seçiniz.");
    });
  }

  public Fkb getFkbPagingAsCreate() {
    // Integer lnBeginIndex = getFxTableView().getLnPageStartIndexInit() - 1;
    // Integer lnPageSize = getFxTableView().getLnPageSizeInit();
    getFkbPagingInit().addFiCol(FicFtQuery.fqpLnPageOffset(), getLnPageStartIndexInit() - 1);
    getFkbPagingInit().addFiCol(FicFtQuery.fqpLnPageLength(), getLnPageSizeInit());
    return getFkbPagingInit();
  }

  public Fkb getFkbPagingInit() {
    if (fkbPaging == null) {
      fkbPaging = new Fkb();
    }
    return fkbPaging;
  }

  public void setFkbPaging(Fkb fkbPaging) {
    this.fkbPaging = fkbPaging;
  }

  public void setFiColsAsFkbAsync(List<FiCol> colsTable) {
    Platform.runLater(() -> {
      removeItemsAllFi();
      removeColsAllFi();
      addAllFiColsAutoAsFkb(colsTable);
      refresh();
      // tekrar datayı eklemek istersek
      //ObservableList<MyData> data = tableView.getItems();
      //
      //tableView.getItems().clear();
      //tableView.getColumns().clear();
      //
      //// sütunları oluştur
      //
      //tableView.getItems().setAll(data);
    });
  }

  public void setFiColsAsFkbAsyncByTvLnId(List<FiCol> colsTable, Integer tvLnId) {
    // ilk kontrolde boş/null olacağı için boştayken yapılması lazım
    if (tvLnId == null || getTvLnIdNtn() != tvLnId) {
      setFiColsAsFkbAsync(colsTable);
      setTvLnId(tvLnId);
    }
  }

  public void setFiColsAsFkbAsyncByTvTxId(List<FiCol> colsTable, String tvTxId) {
    // ilk kontrolde boş olacağı için boştayken yapılması lazım
    if (!FiString.isEmptyTrim(tvTxId) && !getTvTxIdNtn().equals(tvTxId)) {
      setFiColsAsFkbAsync(colsTable);
      setTvTxId(tvTxId);
    }
  }

  public Integer getTvLnIdNtn() {
    if (tvLnId == null) {
      return -1;
    }
    return tvLnId;
  }

  public void setTvLnId(Integer tvTxId) {
    this.tvLnId = tvTxId;
  }

  public TriConsumer<TableRow, Boolean, Object> getFnRowHighlight() {
    return fnRowHighlight;
  }

  public void setFnRowHighlight(TriConsumer<TableRow, Boolean, Object> fnRowHighlight) {
    this.fnRowHighlight = fnRowHighlight;
  }

  public FicList getFicListEkKriter() {
    return ficListEkKriter;
  }

  public FicList getFicListEkKriterInit() {
    if (ficListEkKriter == null) {
      ficListEkKriter = new FicList();
    }
    return ficListEkKriter;
  }

  public void setFicListEkKriter(FicList ficListEkKriter) {
    this.ficListEkKriter = ficListEkKriter;
  }

  public String getTvTxId() {
    return tvTxId;
  }

  public String getTvTxIdNtn() {
    if (tvTxId == null) {
      return "";
    }
    return tvTxId;
  }

  public void setTvTxId(String tvTxId) {
    this.tvTxId = tvTxId;
  }

  public void setupStandartFkb(FicList ficList) {
    setBoEnableRemoteFilterEditor(true);
    setBoEnableLocalFilterEditor(true);
    setBoEnableSummaryHeader(true);
    //setEntityClass(MkCariHar.class);

    if (ficList != null) {
      addAllFiColsAutoAsFkb(ficList);
    }

    //setLnPageSize(30);
    //setColRemoteFilterEnterEvent(event -> pullTableData());
    //setFnPageChanged(this::pullTableData);
    //activatePageToolbar();

//    getFxTableView().onRowDoubleClickEventByEntityFi(carihar -> {
//      ModBelgeIcerik modBelgeIcerik = new ModBelgeIcerik(carihar, true);
//      modBelgeIcerik.openAsNonModal();
//    });

    //pullTableData();
  }
}