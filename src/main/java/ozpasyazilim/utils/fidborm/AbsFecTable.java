package ozpasyazilim.utils.fidborm;

import ozpasyazilim.utils.datatypes.Fkf;
import ozpasyazilim.utils.table.FiCol;
import ozpasyazilim.utils.table.FicList;

/**
 * metod ağırlıklı olduğu içim ramde az yer tutar
 *
 */
public abstract class AbsFecTable {

  // Abstract Methods

  public abstract FiCol qcfTxSqTableName();

  public abstract Fkf getFkfAll();

  // Kalıtım için metodlar

  /**
   * Primary Key alanlarını döndürür
   * <p>
   * alt sınıflarda override edilmelidir
   *
   * @return
   */
  public FicList getFicListPk() {
    return new FicList();
  }

  public FiCol getFicIdentity() {
    return null;
  }

  public FicList getFicListCandId() {
    return new FicList();
  }

  public FiCol qcfTxSqTableNameNtn() {
    if (qcfTxSqTableName() == null) {
      return new FiCol();
    }
    return qcfTxSqTableName();
  }

  public Fkf getFkfAllNtn() {
    if (getFkfAll() == null) {
      return new Fkf();
    }
    return getFkfAll();
  }

  public FicList getFclDto() {
    return null;
  }

  public String getTxTableNameByFec() {
    return qcfTxSqTableNameNtn().getFcTxHeader();
  }

  //--- AbsFicTable için eklendi - sonradan çıkarılacak (2026-11-13)
  public static String getTxTableName() {
    return "";
  }

  public String getITxTableName() {
    return getTxTableName();
  }

  public String getITxPrefix() {
    return "";
  }

  public FicList genITableCols() {
    return new FicList();
  }

  public FicList genITableColsTrans() {
    return new FicList();
  }

  //---end


}
