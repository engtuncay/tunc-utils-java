package ozpasyazilim.utils.fiMetas;

// Java FiCol Class Generation - v0.4

import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.FicList;
import ozpasyazilim.utils.fiContainers.Fkf;
import ozpasyazilim.utils.fiDbOrm.AbsFicTable;

public class FicFtQuery extends AbsFicTable {


  public static FicList genTableCols() {
    FicList ficList = new FicList();

    ficList.add(fqpLnPageOffset());
    ficList.add(fqpLnPageLength());
    ficList.add(fqpLnTotalCount());
    ficList.add(fqpLnPageNo());


    return ficList;
  }

  public static FicList genTableColsTrans() {
    FicList ficList = new FicList();


    return ficList;
  }

  public static FiCol fqpLnPageOffset() {
    FiCol fiCol = new FiCol("fqpLnPageOffset");
    fiCol.setFcTxFieldType("int");

    return fiCol;
  }

  public static FiCol fqpLnPageLength() {
    FiCol fiCol = new FiCol("fqpLnPageLength");
    fiCol.setFcTxFieldType("int");

    return fiCol;
  }

  public static FiCol fqpLnTotalCount() {
    FiCol fiCol = new FiCol("fqpLnTotalCount");
    fiCol.setFcTxFieldType("int");

    return fiCol;
  }

  public static FiCol fqpLnPageNo() {
    FiCol fiCol = new FiCol("fqpLnPageNo");
    fiCol.setFcTxFieldType("int");

    return fiCol;
  }


  public static Fkf getFkbFieldsAll() {

    Fkf fkb = new Fkf();

    fkb.addFic(fqpLnPageOffset());
    fkb.addFic(fqpLnPageLength());
    fkb.addFic(fqpLnTotalCount());
    fkb.addFic(fqpLnPageNo());

    return fkb;
  }

  public static Fkf getFkbDdFields() {

    Fkf fkb = new Fkf();


    return fkb;
  }

}
