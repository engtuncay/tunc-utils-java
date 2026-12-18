package ozpasyazilim.utils.fidborm;

import ozpasyazilim.utils.datatypes.Fkf;
import ozpasyazilim.utils.table.FiCol;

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
