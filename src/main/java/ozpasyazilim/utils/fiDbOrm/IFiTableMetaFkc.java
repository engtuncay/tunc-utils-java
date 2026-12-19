package ozpasyazilim.utils.fiDbOrm;

import ozpasyazilim.utils.fiContainers.FkbList;

public interface IFiTableMetaFkc {

    String getITxTableName();

    FkbList genITableCols();

    FkbList genITableColsTrans();
}
