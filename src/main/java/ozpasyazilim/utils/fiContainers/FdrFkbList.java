package ozpasyazilim.utils.fiContainers;

import ozpasyazilim.utils.fiCores.FiConsole;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiContainers.FkbList;
import ozpasyazilim.utils.fiLogs.Loghelper;
import ozpasyazilim.utils.fiLogs.FiMetaLogType;

public class FdrFkbList extends Fdr<FkbList> {

  public FdrFkbList() {
  }

  public FdrFkbList(Boolean boResult) {
    super(boResult);
  }

  public FdrFkbList(FnResultGen fnKayitSonuc) {
    super(fnKayitSonuc);
  }

  public FdrFkbList(Integer rowCountUpdateWithUpBoResult) {
    super(rowCountUpdateWithUpBoResult);
  }

  public FdrFkbList(Boolean boResult, Integer rowCountUpdate) {
    super(boResult, rowCountUpdate);
  }

  public FdrFkbList(Integer rowCountUpdate, Exception ex) {
    super(rowCountUpdate, ex);
  }

  public FdrFkbList(Integer rowCountUpdate, Boolean boResult) {
    super(rowCountUpdate, boResult);
  }

  public FdrFkbList(Boolean boResult, Exception ex) {
    super(boResult, ex);
  }

  public FdrFkbList(FiResponse fiResponse) {
    super(fiResponse);
  }

  public FdrFkbList(Boolean boResult, String message) {
    super(boResult, message);
  }

  public FdrFkbList(Boolean boResult, String message, FiMetaLogType fiMetaLogType) {
    super(boResult, message, fiMetaLogType);
  }

  public FdrFkbList(Boolean boResult, String txMessage, Boolean boAddException) {
    super(boResult, txMessage, boAddException);
  }

  public FdrFkbList(String txMessage) {
    super(txMessage);
  }

  public void logDebugList() {
    Loghelper.get(getClass()).debug("Log FkbList Output");

    for (int i = 0; i < getValue().size(); i++) {
      Fkb fkb = getValue().get(i);
      Loghelper.get(getClass()).debug("index:" + i);
      Loghelper.get(getClass()).debug(FiConsole.textFkb(fkb));
    }

  }
}
