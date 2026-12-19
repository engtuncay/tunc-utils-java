package ozpasyazilim.utils.fiDbOrm;

import ozpasyazilim.utils.datatypes.FkbList;

public interface IFiTableMetaFkc {

    String getITxTableName();

    FkbList genITableCols();

    FkbList genITableColsTrans();
}
