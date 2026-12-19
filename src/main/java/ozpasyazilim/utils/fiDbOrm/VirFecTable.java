package ozpasyazilim.utils.fiDbOrm;

import ozpasyazilim.utils.datatypes.Fkf;

/**
 * Vir : Virtual or Empty AbsFecTable
 */
public class VirFecTable extends AbsFecTable {


  @Override
  public FiCol qcfTxSqTableName() {
    return null;
  }

  @Override
  public Fkf getFkfAll() {
    return null;
  }

}
