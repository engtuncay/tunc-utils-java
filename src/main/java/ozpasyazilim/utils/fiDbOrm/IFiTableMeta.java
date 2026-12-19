package ozpasyazilim.utils.fiDbOrm;

public interface IFiTableMeta {

    String getITxTableName();

    FicList genITableCols();

    FicList genITableColsTrans();
}
