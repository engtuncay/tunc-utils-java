package ozpasyazilim.utils.fiDbOrm;

import ozpasyazilim.utils.fiContainers.Fkf;

/**
 * metod ağırlıklı olduğu içim ramde az yer tutar
 *
 */
public abstract class AbsFecTable {

  // Abstract Methods

  public abstract FiCol qcfTxSqTableName();

  public abstract Fkf getFkfAll();

  //--end abstract methods

  // Kalıtım için metodlar

  /**
   * Primary Key alanlarını döndürür
   * <p>
   * alt sınıflarda override edilmelidir
   *
   * @return FicList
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




}//---end class
