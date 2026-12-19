package ozpasyazilim.utils.javafx.gui.fxcomponents;

import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiContainers.Fdr;
import ozpasyazilim.utils.fiDbOrm.FiCol;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class FxFormConfig<EntClazz> {

  private List<FiCol> listFormElements;
  private FormType formType;
  private EntClazz formEntity; // 21-10-30 eklendi
  private Fkb fkbEntity; // 26-04-29

  private Function<FxFormMig,Fdr> fnFormSave;

  private Function<FxFormMig,Fdr> fnFormSave2;

  /**
   * Form güncellemek amacıyla açıldığını belirtir
   */
  private Boolean boUpdateForm; // 21-10-30 eklendi

  private Boolean boReadOnlyForm;

  private Function<FxFormMig, Fdr> fnValidateForm;

  // Miggen için yapılmış
  private Function<FxFormMiga, Fdr> fnValidateFormForFormMigaGen;

  public FxFormConfig() {
  }

  public FxFormConfig(List<FiCol> fiCols) {
    this.listFormElements = fiCols;
  }

  public List<FiCol> getListFormElements() {
    return listFormElements;
  }

  public List<FiCol> getListFormElementsInit() {
    if (listFormElements == null) {
      listFormElements = new ArrayList<>();
    }
    return listFormElements;
  }

  public void setListFormElements(List<FiCol> listFormElements) {
    this.listFormElements = listFormElements;
  }

  public FormType getFormType() {
    return formType;
  }

  public FormType getFormTypeOrDef() {
    if (formType == null) {
      return FormType.PlainFormV1;
    }
    return formType;
  }

  public void setFormType(FormType formType) {
    this.formType = formType;
  }

  public Boolean getBoUpdateForm() {
    return boUpdateForm;
  }

  public void setBoUpdateForm(Boolean boUpdateForm) {
    this.boUpdateForm = boUpdateForm;
  }

  public EntClazz getFormEntity() {
    return formEntity;
  }

  public void setFormEntity(EntClazz formEntity) {
    this.formEntity = formEntity;
  }

  public Boolean getBoUpdateFormInit() {
    if (boUpdateForm == null) return false;
    return boUpdateForm;
  }

  public Boolean getBoReadOnlyForm() {
    return boReadOnlyForm;
  }

  public void setBoReadOnlyForm(Boolean boReadOnlyForm) {
    this.boReadOnlyForm = boReadOnlyForm;
  }

  public Function<FxFormMig, Fdr> getFnValidateForm() {
    return fnValidateForm;
  }

  public void setFnValidateForm(Function<FxFormMig, Fdr> fnValidateForm) {
    this.fnValidateForm = fnValidateForm;
  }

  public Function<FxFormMiga, Fdr> getFnValidateFormForFormMigaGen() {
    return fnValidateFormForFormMigaGen;
  }

  public void setFnValidateFormForFormMigaGen(Function<FxFormMiga, Fdr> fnValidateFormForFormMigaGen) {
    this.fnValidateFormForFormMigaGen = fnValidateFormForFormMigaGen;
  }

  public Function<FxFormMig, Fdr> getFnFormSave() {
    return fnFormSave;
  }

  public void setFnFormSave(Function<FxFormMig, Fdr> fnFormSave) {
    this.fnFormSave = fnFormSave;
  }

  public Fkb getFkbEntity() {
    return fkbEntity;
  }

  public void setFkbEntity(Fkb fkbEntity) {
    this.fkbEntity = fkbEntity;
  }

  public Function<FxFormMig, Fdr> getFnFormSave2() {
    return fnFormSave2;
  }

  public void setFnFormSave2(Function<FxFormMig, Fdr> fnFormSave2) {
    this.fnFormSave2 = fnFormSave2;
  }

}
