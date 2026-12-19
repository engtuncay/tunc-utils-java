package ozpasyazilim.utils.fimetas.ficUtils;// FiCol Class Generation v1

import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.FicList;
import ozpasyazilim.utils.fiDbOrm.IFiTableMeta;

public class FicOksCoding implements IFiTableMeta {

    public static String getTxTableName() {
        return "OksCoding";
    }

    public String getITxTableName() {
        return getTxTableName();
    }

    public FicList genITableCols() {
        return genTableCols();
    }

    public FicList genITableColsTrans() {
        return genTableColsTrans();
    }

    public static String getTxPrefix() {
        return "oks";
    }

    public String getITxPrefix() {
        return getTxPrefix();
    }


    public static FicList genTableCols() {
        FicList ficList = new FicList();

        ficList.add(okTableName());
        ficList.add(okTableFields());
        ficList.add(okCsvFields());
        ficList.add(okTxWhere());


        return ficList;
    }

    public static FicList genTableColsTrans() {
        FicList ficList = new FicList();


        return ficList;
    }

    public static FiCol okTableName() {
        FiCol fiCol = new FiCol("okTableName");

        return fiCol;
    }

    public static FiCol okTableFields() {
        FiCol fiCol = new FiCol("okTableFields");

        return fiCol;
    }

    public static FiCol okCsvFields() {
        FiCol fiCol = new FiCol("okCsvFields");

        return fiCol;
    }

    public static FiCol okTxWhere() {
        FiCol fiCol = new FiCol("okTxWhere");

        return fiCol;
    }


}
