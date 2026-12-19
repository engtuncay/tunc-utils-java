package ozpasyazilim.utils.javafx.gui.fxcomponents;

import javafx.beans.value.ChangeListener;
import javafx.scene.Node;
import javafx.scene.control.Label;
import ozpasyazilim.utils.fiCores.FiBool;
import ozpasyazilim.utils.fiCores.FiCollection;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.javafx.fxwindow.FxWindowCrudCont;
import ozpasyazilim.utils.javafx.gui.fxTableViewExtra.EnumColNodeType;
import ozpasyazilim.utils.fiLogs.Loghelper;
import ozpasyazilim.utils.javafx.mvc.IFiComp;
import ozpasyazilim.utils.fiContainers.Fdr;
import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.FiColsUtil;

import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * FxForm with FxFormConfig
 * <p>
 * Form config bilgileri, FxFormConfig objesinde tutulur.
 *
 * @param <EntClazz>
 */
public class FxFormMig<EntClazz> extends FxMigPaneGenView<EntClazz> implements IFiComp {

  private Class<EntClazz> entityClazz;
  private String uid;

  /**
   * Form konfigurasyonları burada tutulur
   */
  private FxFormConfig<EntClazz> fxFormConfig; // added 27-01-21
  private Boolean boFormInitialized;

  /**
   *
   */
  private ChangeListener<Boolean> fnFocusedChangeListener;

  //private Map<String, FiCol> formElementsMap;

  public FxFormMig() {
    super("insets 0");
  }

  public FxFormMig(Class<EntClazz> entityClazz) {
    super("insets 0");
    this.entityClazz = entityClazz;
  }

  /**
   * FormConfig oluşturularak listFormElements kaydedilir.
   *
   * @param listFormElements
   */
  public FxFormMig(List<FiCol> listFormElements) {
    super("insets 0");
    getFxFormConfigInit().setListFormElements(listFormElements);
  }

  public FxFormMig(List<FiCol> listFormElements, Boolean boInit) {
    super("insets 0");
    if (FiBool.isTrue(boInit)) {
      initContWitDefaultForm(listFormElements);
    }
  }

  public FxFormMig(FxFormConfig<EntClazz> fxFormConfig) {
    initContWitConfig(fxFormConfig);
  }

  public void initContWitConfig(FxFormConfig fxFormConfig) {
    setFxFormConfig(fxFormConfig);
    initCont();
  }

  // ********************* Main

  /**
   * form initialize edilmişse tekrar initialize etme
   * <p>
   * ancak boFormInitialized false yapılırsa, tekrar init yapılır
   */
  public void initCont() {
    // Form bir kere initialize edilir
    if (FiBool.isTrue(getBoFormInitialized())) return;

    // form initialized edildiğini belirtir
    setBoFormInitialized(true);

    // Form Elemanları Kontrolü
    if (FiCollection.isEmpty(getFxFormConfigInit().getListFormElements())) {
      add(new FxLabel("Form Elemanları Tanımlanmamış !!!"), "span,pushx,growx");
      Loghelper.get(getClass()).debug("Form Elemanları Tanımlanmamış");
      return;
    }

    // default form type specified
    if (getFormTypeSelected() == null) setFormTypeSelected(FormType.PlainFormV1);

    // Form Tiplerine Göre Form Oluşturma metodlarına Yönlendirme

    if (getFormTypeSelected() == FormType.PlainFormV1) {
      initPlainFormV1();
    }

    if (getFormEntity() != null) {
      FxEditorFactory.updateFiColsCompsWitFormEntityByEditorValue(getListFormElementsInit(), getFormEntity());
    }

    if (getFormConfigFkbEntity() != null) {
      FxEditorFactory.updateFiColsCompsWitFormEntityByEditorValue(getListFormElementsInit(), getFormConfigFkbEntity());
    }

    // Form Değerleri Yüklendikten sonraki Lifecycle metodu çalıştırılır
    trigEventsAfterLoadFormValue();

    //Loghelper.get(getClass()).debug("Null Form Type");
  }


  private void initPlainFormV1() {

    List<FiCol> listFormElements = getListFormElementsInit();

    if (FiCollection.isEmpty(listFormElements)) return;

    //Loghelperr.debug(getClass(), "Plain Form By Editor");

    // fxform migpane daha önceden doldurulmuşsa, çıkarılıp temizlenir
    if (!getChildren().isEmpty()) {
      getChildren().remove(0, getChildren().size() - 1);
    }

    for (FiCol fiCol : listFormElements) {
      //Loghelper.get(getClass()).debug("FiCol in Form" + fiCol.getFieldName());
      //Loghelper.get(getClass()).debug(FiConsole.textObjectFieldsNtn(fiCol));

      // hidden olanlar için formda hiç bir şey gösterilmez, node oluşturulmaz
      if (FiBool.isTrue(fiCol.getBoHidden())) {
        continue;
      }

      // Tek satır label göstermek için
      if (fiCol.getColEditorClassNtn().equals(EnumColNodeType.FxLabelRowComment.toString())) {
        FxLabel fxLabelComment = new FxLabel(fiCol.getFcTxHeader());
        add(fxLabelComment, "span,pushx,growx");
        continue;
      }

      Label lblForm = new Label(fiCol.getFcTxHeader());
      add(lblForm, "width 30%,wmax 150,wmin 120");

      // Editor comp (node) oluşturulur
      Node node = FxEditorFactory.genEditorNodeFullLifeCycle(fiCol, getFormEntity());

      if (FiBool.isTrue(getFxFormConfigInit().getBoReadOnlyForm()) || FiBool.isFalse(fiCol.getBoEditable())) {
        node.setDisable(true);
      }

      // getFormEntityForEdit() yerin getFormEntity getirildi 213010
      if (getFormEntity() != null && FiBool.isTrue(fiCol.getBoNonUpdatable())) {
        node.setDisable(true);
      }

      if (fiCol.getPrefSize() != null) {
        String txCc = String.format("width %s,wrap", fiCol.getPrefSize().toString());
        add(node, txCc);
        //Loghelper.get(getClass()).debug("Field: " + fiCol.getFcTxFieldName() + " cc:" + txCc);
      } else {
        String txCc = FxMigHp.bcc("growx,pushx,wrap").addCcByColTypeForFxForm(fiCol).getCc();
        add(node, txCc);
        //Loghelper.get(getClass()).debug("Field: " + fiCol.getFcTxFieldName() + " cc:" + txCc);
      }

    } // tblCol for döngüsü sonu

  }

  /**
   * !!! Form içinden kullanıcının girdiği değerler buradan alınmaz. getFormAsFiKeybean den alınmalı
   *
   * @return
   */
  public FiColsUtil getFiColsUtil() {
    return FiColsUtil.bui(getListFormElementsInit());
  }

  public List<FiCol> getListFormElementsInit() {
    return getFxFormConfigInit().getListFormElementsInit();
  }

  public Node getNode(Object fieldName) {
    return FxEditorFactory.getEditorNodeByFieldName(getListFormElementsInit(), fieldName.toString());
  }

  public <T> T getFormAsObject(Class<T> clazz) {
    return FxEditorFactory.bindFormToEntityByEditorNode(getListFormElementsInit(), clazz);
  }

  public void getFormAsEntity(EntClazz formMikroKodDegistir) {
    FxEditorFactory.updateFiColsCompsWitFormEntityByEditorValue(getListFormElementsInit(), formMikroKodDegistir);
  }

  public Fkb getFormAsFkb() {
    return FxEditorFactory.bindFormToFkbByEditorNodeV2(getListFormElementsInit());
  }

  public List<FiCol> getListFiColWithFormValue() {
    FxEditorFactory.bindFormValueToFiColListByEditor(getListFormElementsInit());
    return getListFormElementsInit();
  }

  public EntClazz bindFormToEntity() {
    if (getEntityClazz() == null) setAutoClass();
    EntClazz formEntity = FxEditorFactory.bindFormToEntityByEditorNode(getListFormElementsInit(), getEntityClazz());
    return formEntity;
  }

  public EntClazz bindFormToEntityObject(Object entity) {
    if (getEntityClazz() == null) setAutoClass();
    EntClazz formEntity = FxEditorFactory.bindFormToEntityByEditorNode(getListFormElementsInit(), getEntityClazz());
    return formEntity;
  }

  public <PrmEntClazz> PrmEntClazz bindFormToEntity(Class<PrmEntClazz> entClazz) {
    if (entClazz == null) return null;
    PrmEntClazz formEntity = FxEditorFactory.bindFormToEntityByEditorNode(getListFormElementsInit(), entClazz);
    return formEntity;
  }

  public void clearFormFields() {
    FxEditorFactory.clearValuesOfFormFields(getListFormElementsInit());
  }

  public void setFormElementsHp1(List<FiCol> listFormElements, FormType formType, EntClazz formEntityForEdit, EntClazz formEntityForInsert) {

    FxFormConfig<EntClazz> fxFormConfig = new FxFormConfig();
    fxFormConfig.setFormType(formType);
    fxFormConfig.setListFormElements(listFormElements);
    if (formEntityForEdit != null) fxFormConfig.setFormEntity(formEntityForEdit);
    if (formEntityForInsert != null) fxFormConfig.setFormEntity(formEntityForInsert);
    setFxFormConfig(fxFormConfig);

    initCont();
  }

  public void setupFormElementsHp3(List<FiCol> listFormElements, FormType formType, EntClazz formEntity) {
    FxFormConfig<EntClazz> fxFormConfig = new FxFormConfig();
    fxFormConfig.setFormType(formType);
    fxFormConfig.setListFormElements(listFormElements);
    fxFormConfig.setFormEntity(formEntity);
    setFxFormConfig(fxFormConfig);
    initCont();
  }

  public void setupFormElementsHp2(List<FiCol> listFormElements, FormType formType) {
    FxFormConfig<EntClazz> fxFormConfig = new FxFormConfig();
    fxFormConfig.setFormType(formType);
    fxFormConfig.setListFormElements(listFormElements);
    setFxFormConfig(fxFormConfig);

    initCont();
  }


  private Map<String, FiCol> getFormMap() {
    return FiCollection.listToMapSingle(getListFormElementsInit(), FiCol::getFcTxFieldName);
  }

  /**
   * Form ve Entity varsa yüklendikten sonra çalıştırılacak fonksiyonlar
   */
  private void trigEventsAfterLoadFormValue() {

    getListFormElementsInit().forEach(fiTableCol -> {
      if (fiTableCol.getFnEditorNodeRendererAfterFormLoad() != null) {
        fiTableCol.getFnEditorNodeRendererAfterFormLoad().accept(getFormEntity(), fiTableCol.getColEditorNode());
      }
    });

    getListFormElementsInit().forEach(fiTableCol -> {
      if (fiTableCol.getFnEditorNodeRendererAfterFormLoad2() != null) {
        fiTableCol.getFnEditorNodeRendererAfterFormLoad2().accept(getFormEntity(), fiTableCol.getColEditorNode(), getListFormElementsInit());
      }
    });

  }

  // Helper Setups
  public void initContWitDefaultForm(List<FiCol> listFormElements) {
    FxFormConfig fxFormConfig = new FxFormConfig();
    fxFormConfig.setListFormElements(listFormElements);
    fxFormConfig.setFormType(FormType.PlainFormV1);
    setFxFormConfig(fxFormConfig);
    initCont();
  }

  public void initContWitFormType(List<FiCol> listFormElements, FormType formType) {
    FxFormConfig fxFormConfig = new FxFormConfig();
    fxFormConfig.setListFormElements(listFormElements);
    fxFormConfig.setFormType(formType);
    setFxFormConfig(fxFormConfig);
    initCont();
  }


  public Object getEntityByFilterNode(Class clazz) {
    return FxEditorFactory.bindFormToEntityByFilterNode(getListFormElementsInit(), clazz);
  }

  public FormType getFormTypeSelected() {
    return getFxFormConfigInit().getFormTypeOrDef();
  }

  public void setAutoClass() {
    if (getEntityClazz() == null) {
      this.entityClazz = (Class<EntClazz>) ((ParameterizedType) this.getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }
  }

  public void setFormTypeSelected(FormType formTypeSelected) {
    getFxFormConfigInit().setFormType(formTypeSelected);
  }

  public String getUid() {
    return uid;
  }

  public void setUid(String uid) {
    this.uid = uid;
  }

  public Class<EntClazz> getEntityClazz() {
    return entityClazz;
  }

  public void setEntityClazz(Class<EntClazz> entityClazz) {
    this.entityClazz = entityClazz;
  }

  public void setListFormElements(List<FiCol> listFormElements) {
    getFxFormConfigInit().setListFormElements(listFormElements);
  }

  public FxFormConfig<EntClazz> getFxFormConfigInit() {
    if (fxFormConfig == null) {
      fxFormConfig = new FxFormConfig<>();
    }
    return fxFormConfig;
  }

  public FxFormConfig<EntClazz> getFxFormConfig() {
    return fxFormConfig;
  }

  public void setFxFormConfig(FxFormConfig<EntClazz> fxFormConfig) {
    this.fxFormConfig = fxFormConfig;
  }

  public Boolean getBoUpdateForm() {
    return getFxFormConfigInit().getBoUpdateForm();
  }

  public Boolean getBoUpdateFormInit() {
    return getFxFormConfigInit().getBoUpdateFormInit();
  }

  public void setBoUpdateForm(Boolean boUpdateForm) {
    getFxFormConfigInit().setBoUpdateForm(boUpdateForm);
  }

  public Boolean getBoFormInitialized() {
    return boFormInitialized;
  }

  public void setBoFormInitialized(Boolean boFormInitialized) {
    this.boFormInitialized = boFormInitialized;
  }

  public void loadEntityToForm(EntClazz formEntity) {
    setFormConfigEntity(formEntity);

//		for (FiCol fiCol : getListFormElements()) {
//
//			// comp'a değer atanır
//			FxEditorFactory.setNodeValueByCompClass(fiCol.getColEditorNode(), fiCol.getColEditorClass(), fiCol.getColEditorValue());
//
//			fiCol.doNodeOperationsAfterInitialValue1(formEntity,fiCol.getColEditorNode());
//			fiCol.doNodeOperationsAfterInitialValue2(formEntity,fiCol.getColEditorNode());
//		}

    FxEditorFactory.updateFiColsCompsWitFormEntityByEditorValue(getListFormElementsInit(), getFormEntity());
    trigEventsAfterLoadFormValue();
  }

  public EntClazz getFormEntity() {
    return getFxFormConfigInit().getFormEntity();
  }

  public Fkb getFormConfigFkbEntity() {
    return getFxFormConfigInit().getFkbEntity();
  }

  public void setFormConfigEntity(EntClazz formEntity) {
    getFxFormConfigInit().setFormEntity(formEntity);
  }

  public void setFormEntityForEdit(EntClazz formEntityForEdit) {
    setBoUpdateForm(true);
    setFormConfigEntity(formEntityForEdit);
  }

  public void formFocusListener(ChangeListener<Boolean> fnFocusedChangeListener) {
    if (getFnFocusedChangeListener() != null) {
      for (FiCol listFormElement : getListFormElementsInit()) {
        listFormElement.getColEditorNode().focusedProperty().removeListener(getFnFocusedChangeListener());
      }
    }

    setFnFocusedChangeListener(fnFocusedChangeListener);
    for (FiCol listFormElement : getListFormElementsInit()) {
      listFormElement.getColEditorNode().focusedProperty().addListener(getFnFocusedChangeListener());
    }
  }

  public ChangeListener<Boolean> getFnFocusedChangeListener() {
    return fnFocusedChangeListener;
  }

  public void setFnFocusedChangeListener(ChangeListener<Boolean> fnFocusedChangeListener) {
    this.fnFocusedChangeListener = fnFocusedChangeListener;
  }

  public void showAsDialog(String connProfile) {
    FxWindowCrudCont fiCrudWindow = new FxWindowCrudCont(connProfile);
    fiCrudWindow.initCont();

    fiCrudWindow.addCrudSaveButtonAndAction();

    fiCrudWindow.getBtnCrudSaveAndClose().setOnAction(event -> {
      Fdr fdrResult = getFxFormConfigInit().getFnFormSave().apply(this);

      if (fdrResult.isTrueBoResult()) {
        fiCrudWindow.closeStageWithDoneReason();
      } else {
        FxDialogShow.showPopWarn("Hata var");
      }
    });

    fiCrudWindow.setCrudForm(this);
    fiCrudWindow.addCrudFormToMigContent();
    fiCrudWindow.openAsNonModal();


  }

  public void setupForm(List<FiCol> listFormElements, FormType formType) {
    FxFormConfig fxFormConfig = new FxFormConfig();
    fxFormConfig.setListFormElements(listFormElements);
    fxFormConfig.setFormType(formType);
    setFxFormConfig(fxFormConfig);
    initCont();
  }

  public void refreshData(Fkb formFkbEntity) {
    FxEditorFactory.updateFiColsCompsWitFkbEntityByEditorValue(getListFormElementsInit(), formFkbEntity);
  }

  public void setFormFkbData(Fkb fkbForm) {
    refreshData(fkbForm);
  }

  /**
   * Formda null olanlar hariç şekilde Fkb döner
   *
   * @return
   */
  public Fkb getFormAsFkbNotNullFields() {

    Fkb formAsFkb = FxEditorFactory.getFkbColsByEditorNodeForFiCols(getListFiColWithFormValue());

    List<Object> listDeletedKey = new ArrayList<>();

    formAsFkb.forEach((key, value) -> {
      if (value == null) {
        listDeletedKey.add(key);
      }
    });

    for (Object key : listDeletedKey) {
      formAsFkb.remove(key);
    }

    return formAsFkb;
  }

}

//package ozpasyazilim.utils.gui.fxcomponents;
//
//import ozpasyazilim.utils.fiDbOrm.FiCol;
//import java.util.List;
//
//public class FxFormMigGen extends FxFormMigGen<Object> {
//
//  public FxFormMig() {
//  }
//
//  public FxFormMig(Class<Object> entityClazz) {
//    super(entityClazz);
//  }
//
//  public FxFormMig(List<FiCol> listFormElements) {
//    super(listFormElements);
//  }
//
//  public FxFormMig(List<FiCol> listFormElements, Boolean boInit) {
//    super(listFormElements, boInit);
//  }
//
//  /**
//   * super'de initCont(!!!) otomatik çalıştırılır
//   *
//   * @param fxFormConfig
//   */
//  public FxFormMig(FxFormConfig<Object> fxFormConfig) {
//    super(fxFormConfig);
//  }
//
//
//
//}