package ozpasyazilim.utils.javafx.gui.fxcomponents;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Separator;
import net.miginfocom.layout.AC;
import net.miginfocom.layout.LC;
import org.tbee.javafx.scene.layout.MigPane;
import ozpasyazilim.utils.fiCores.FiString;

/**
 * Constraint Abbr.
 * <p>
 * cc component constraint, cell constraint  (migpane'e add yapılırken verilen constraint)
 * <p>
 * lcg layout-constraint-general,lrc:layout-row-constr., lcc:layout-col-constr.
 * <p>
 * Constraint yardımcı {@link FxMigHp} class ını kulllan
 */
public class FxMigPane extends MigPane {

  public FxMigPane() {
    super();
  }

  public FxMigPane(LC layoutConstraints) {
    super(layoutConstraints);
  }

  public FxMigPane(LC layoutConstraints, AC colConstraints) {
    super(layoutConstraints, colConstraints);
  }

  public FxMigPane(LC layoutConstraints, AC colConstraints, AC rowConstraints) {
    super(layoutConstraints, colConstraints, rowConstraints);
  }

  public FxMigPane(String layoutConstraints) {
    super(layoutConstraints);
  }

  public FxMigPane(String layoutConstraints, String colConstraints) {
    super(layoutConstraints, colConstraints);
  }

  public FxMigPane(String layoutConstraints, String colConstraints, String rowConstraints) {
    super(layoutConstraints, colConstraints, rowConstraints);
  }

  public FxMigPane(FxMigHp fxMigHp) {
    super(fxMigHp.getLcgPrepOnly(), fxMigHp.getLayColConst(), fxMigHp.getLayRowConst());
  }

  public static String ccHeight(int height) {
    return ",h " + height;
  }

//  public static String ccHeightPerc(int heightPercentage) {
//    return ",h " + heightPercentage + "%";
//  }

//  public static String ccWidth(int width) {
//    return ",w " + width;
//  }

//  public static String ccPrefWidth(int i) {
//    return ",w :" + i + ":" + i;
//  }

  public static FxMigPane buiStandard1() {
    return new FxMigPane(FxMigHp.getLcgStd1InsetGap0());
  }

  public static FxMigPane buiStandard2() {
    return new FxMigPane(FxMigHp.getLcgStd2Inset0Gap50());
  }

  public void wrapFi() {
    add(new FxLabel(""), "span,wrap");
  }

  public void addGrowXPushXSpan(Node node) {
    add(node, "growx,pushx,span");
  }

  public void addGrowXPushX(Node node) {
    add(node, "growx,pushx");
  }

  public void addGrowXPushXSpan(Node node, String extra) {
    add(node, appendExtra("growx,pushx,span", extra));
  }

  public void addSpanWrap(Node node) {
    add(node, "span,wrap");
  }

  /**
   * {@link FxMigHp} cc (cell constraint) yardımcı sınıfı kullan
   *
   * @param node
   * @param txCustomConstraints
   */
  public void addCustom(Node node, String txCustomConstraints) {
    add(node, txCustomConstraints);
  }

  private String appendExtra(String constraint, String extra) {

    if (FiString.isEmptyTrim(extra)) {
      return constraint;
    }
    // extra is full
    String seperator = FiString.getCommaIfNotEmpty(constraint);
    return FiString.orEmpty(constraint) + seperator + extra;
  }

  public void addGrowPushSpan(Node node) {
    add(node, "grow,push,span,wrap");
  }

  //public void addGrowPushSpanWrap(Node node) {
//    add(node, "grow,push,span,wrap");
//  }

  public void addWitWrap(Node node) {
    add(node, "wrap");
  }

  public void addGrowPushSpan(Node node, String extra) {
    add(node, appendExtra("grow,push,span", extra));
  }

  public void addGrowSpan(Node node, String extra) {
    add(node, appendExtra("grow,span", extra));
  }

  public void addBtnWitIcon(Node node, String extra) {
    add(node, FxMigHp.bui().ccAppend("aligny center").ccAppend(extra).getCc());
  }

  public void addBtnWitIcon(Node node) {
    addBtnWitIcon(node, "");
  }

  public void addSpan(Node node) {
    add(node, "span");
  }

  public void addSpan(Node node, String extra) {
    add(node, appendExtra("span", extra));
  }



  /**
   * Yatay çizgi ekler
   *
   * @return seperator node
   */
  public Separator addSeparatorLineHor() {
    Separator separator = new Separator(Orientation.HORIZONTAL);
    addGrowXPushXSpan(separator);
    return separator;
  }

  public FxMigPane addFi(Node node) {
    add(node);
    return this;
  }

  /**
   * root mig'e eklenirse align right yapıyor, mig'içinde
   *
   * @param node
   */
  public void addAlignxRight(Node node) {
    add(node, "alignx right,span"); //alignx right,span
  }

  public void clearNodes() {
    getChildren().clear();

    // Gerekirse layout string'i de yeniden set edebilirsin
    //setLayoutConstraints(new LC());   // ana layout constraint
    // setColumnConstraints(new AC());
    // setRowConstraints(new AC());
  }
}
