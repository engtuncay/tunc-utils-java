package ozpasyazilim.utils.javafx.gui.fxcomponents;

import ozpasyazilim.utils.fiCores.FiString;
import ozpasyazilim.utils.fiMetas.fimCodegen.FimFcFiTypesSpec;
import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.OzColType;

import javax.annotation.Nonnull;

/**
 * Fx MigLayout Helper - Parametreleri için yardımcı metodlar
 * <p>
 * layout constraints - 3'e ayrılır (lcg,lcc,lrc), fakat tek lcg tanımlanması yeterli olur.
 * <p>
 * new MigPane(String lcg) or new MigPane(String lcg, String lcc, String lrc)
 * <p>
 * lcg:layout-constraints-general, lcc:layout-col-constr.,lrc:layout-row-constr. (contructor parametreleri)
 * <p>
 * cc: cell-contraint ise migpane instance'na node eklerken (add ile) verdiğimiz kısıtlar.
 * <p>
 * migpane.addNode(Node node, String cc) metodunda kullanılır.
 * <p>
 * bui metodu ile instance oluşturulup kullanılır (wrapping system)
 */
public class FxMigHp {

  /**
   * Layout Constraits General (constructor based)
   */
  private String layConstGen; // lcg

  /**
   * Layout Column Constraints (constructor based)
   */
  private String layColConst; // lcc

  /**
   * Layout Row Constraints (constructor based)
   */
  private String layRowConst; // lrc

  private String cellConst; //cc

  public static Boolean debugMode = false;

  //

  /**
   * yatay 5 boşluk bırakır node'lar arası
   * <p>
   * "gap x y" : x yatatya boşluk : y dikeyde boşluk
   *
   * @return
   */
  public static String getLcgStd2Inset0Gap50() {
    return "insets 0,gap 5 0";
  }


  @Nonnull
  public static String getLcgStd1InsetGap0() {
    return "insets 0,gap 0 0";
  }

  public static FxMigHp bui() {
    return new FxMigHp();
  }

  public static FxMigHp bcc(String cc) {
    FxMigHp fxMigHp = new FxMigHp();
    fxMigHp.setCellConst(cc);
    return fxMigHp;
  }

  public static FxMigHp blc(String lc) {
    FxMigHp fxMigHp = new FxMigHp();
    fxMigHp.setLayConstGen(lc);
    return fxMigHp;
  }

  public static FxMigHp blc(String lgc, String rc, String lcc) {
    FxMigHp fxMigHp = new FxMigHp();
    fxMigHp.setLayConstGen(lgc);
    fxMigHp.setLayRowConst(rc);
    fxMigHp.setLayColConst(lcc);
    return fxMigHp;
  }

  public FxMigHp ccWidth(String txWidth) {
    addCommaToCc();
    cellConst += "w " + txWidth;
    return this;
  }

  public FxMigHp ccWidth(Integer lnWidth) {
    addCommaToCc();
    cellConst += "w " + lnWidth;
    return this;
  }

  public FxMigHp ccHeight(Integer lnHeight) {
    addCommaToCc();
    cellConst += "h " + lnHeight;
    return this;
  }

  public FxMigHp ccWidthPercent(Integer lnPercent) {
    addCommaToCc();
    cellConst += "w " + lnPercent + "%";
    return this;
  }

  public FxMigHp lcgInsetAndGap(Integer inset, Integer gapx, Integer gapy) {
    appendToLcg(String.format("insets %s,gap %s %s", inset, gapx, gapy));
    return this;
  }
  // panelLayout = new MigLayout("insets 0 0 0 0");
  // setLayout(new MigLayout("gap rel 0", "grow"));
  //setBorder(BorderFactory.createTitledBorder("Sterowanie:"));

  /**
   * @return
   */
  public FxMigHp lcgNoGrid() {
    appendToLcg("nogrid");
    return this;
  }

  private void appendToLcg(String append) {
    addCommaLayConstGenPrev();
    this.layConstGen += append;
  }

  public FxMigHp lcgAlignx(Integer percent) {
    appendToLcg("ax " + percent + "%");
    return this;
  }

  public FxMigHp lcgInset0Gap55() {
    lcgInsetAndGap(0, 5, 5);
    return this;
  }

  public FxMigHp lcgInset0Gap33() {
    lcgInsetAndGap(0, 3, 3);
    return this;
  }


  public FxMigHp lcgInset0Gap50() {
    lcgInsetAndGap(0, 5, 0);
    return this;
  }

  public FxMigHp lcgInset0Gap00() {
    lcgInsetAndGap(0, 0, 0);
    return this;
  }

  public FxMigHp lcgInset0Gap03() {
    lcgInsetAndGap(0, 0, 3);
    return this;
  }

  public FxMigHp lcgInset0Gap05() {
    lcgInsetAndGap(0, 0, 5);
    return this;
  }

//	public FxMigHp lcgInset0Gap010() {
//		lcgInsetAndGap(0, 0,10 );
//		return this;
//	}

  public FxMigHp lcgInset3Gap00() {
    lcgInsetAndGap(3, 0, 0);
    return this;
  }

  public FxMigHp lcgInset3Gap33() {
    lcgInsetAndGap(3, 3, 3);
    return this;
  }

  private void addCommaLayConstGenPrev() {
    if (FiString.isEmptyTrim(getLcgRawInit())) return;
    this.layConstGen += ",";
  }

  /**
   * cc boş değilse sonuna virgül ekler
   */
  private void addCommaToCc() {
    if (FiString.isEmptyTrim(getCcInit())) return;
    this.cellConst += ",";
  }

  public String getLcgPrepOnly() {
    return getLcg();
  }

  public String getLcgRawInit() {
    if (layConstGen == null) {
      layConstGen = "";
    }
    return layConstGen;
  }

  public String getLayRowConst() {
    if (layRowConst == null) {
      layRowConst = "";
    }
    return layRowConst;
  }

  public String getLayColConst() {
    if (layColConst == null) {
      layColConst = "";
    }
    return layColConst;
  }

  /**
   * Layout Constraints
   * <p>
   * MigPane constructor na yazılır  (Lc,Lrc,Lcc)
   *
   * @return
   */
  public String getLcg() {
    if (layConstGen == null) layConstGen = "";

    if (debugMode) {
      if (!layConstGen.contains("debug")) {
        appendToLcg("debug");
      }
    }
    return layConstGen;
  }

  /**
   * Layout Row Constraints
   *
   * @return
   */
  public String genLrc() {
    return layRowConst;
  }

  /**
   * Layout Column Constraint
   *
   * @return
   */
  public String genLcc() {
    return layColConst;
  }



  public String getCcInit() {
    if (cellConst == null) {
      cellConst = "";
    }
    return cellConst;
  }

  /**
   * Component constraint
   *
   * @return
   */
  public String getCc() {
    return cellConst;
  }

  public FxMigHp lcgDebug() {
    appendToLcg("debug");
    return this;
  }

  public void setLayConstGen(String layConstGen) {
    this.layConstGen = layConstGen;
  }

  public void setLayRowConst(String layRowConst) {
    this.layRowConst = layRowConst;
  }

  public void setLayColConst(String layColConst) {
    this.layColConst = layColConst;
  }

  public void setCellConst(String cellConst) {
    this.cellConst = cellConst;
  }

  public FxMigHp addCcByColTypeForFxForm(FiCol fiCol) {

    if (fiCol.getColType() == OzColType.Date || fiCol.getColEditorClass().equals(FxDatePicker.class.getName())
        || FimFcFiTypesSpec.isDate(fiCol.getFcTxFieldType())
    ) {
      ccWmax(150);
      ccWmin(100);
    }

    if (fiCol.getColType() == OzColType.Double
        || FimFcFiTypesSpec.isDouble(fiCol.getFcTxFieldType())
    ) {
      ccWmax(200);
    }

    if (fiCol.getColType() == OzColType.Integer
        || FimFcFiTypesSpec.isInteger(fiCol.getFcTxFieldType())) {
      ccWmax(200);
    }

    return this;
  }

  /**
   * Sets Min Width Value
   *
   * @param lnWminValue
   * @return
   */
  public FxMigHp ccWmin(Integer lnWminValue) {
    if (lnWminValue == null) return this;
    appendCc("wmin " + lnWminValue);
    return this;
  }

  /**
   * Sets Max Width Value
   *
   * @param lnWidthMaxValue
   * @return
   */
  public FxMigHp ccWmax(Integer lnWidthMaxValue) {
    if (lnWidthMaxValue == null) return this;
    appendCc("wmax " + lnWidthMaxValue);
    return this;
  }

  private void appendCc(String value) {
    addCommaToCc();
    setCellConst(getCcInit() + value);
  }

  public FxMigHp ccAppend(String value) {
    addCommaToCc();
    setCellConst(getCcInit() + value);
    return this;
  }

  public FxMigHp ccAlignYTop() {
    appendCc("aligny top");
    return this;
  }

  public FxMigHp lcgInset5Gap00() {
    lcgInsetAndGap(5, 0, 0);
    return this;
  }

  public FxMigHp lcgInset5Gap05() {
    lcgInsetAndGap(5, 0, 5);
    return this;
  }

  public FxMigHp lcgInset5Gap55() {
    lcgInsetAndGap(5, 5, 5);
    return this;
  }

  public FxMigHp ccPushxGrowxSpan() {
    appendCc("pushx,growx,span");
    return this;
  }

  public FxMigHp ccGapAfter(String txGapxPx) {
    appendCc("gapafter " + txGapxPx);
    return this;
  }

  public FxMigHp ccGapBefore(String txGapxPx) {
    appendCc("gapbefore " + txGapxPx);
    return this;
  }


  public FxMigHp ccWrap() {
    appendCc("wrap");
    return this;
  }

}
