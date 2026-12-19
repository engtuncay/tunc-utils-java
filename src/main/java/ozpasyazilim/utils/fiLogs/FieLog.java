package ozpasyazilim.utils.fiLogs;

import ozpasyazilim.utils.fidbanno.FiTable;

/**
 * Fie: Fi - Entity Log (Util Library)
 * <p>
 * Fi Prefix genel util class'lar için kullanılır. Fie ise Entity şeklinde sınıflar için kullanılır.
 */
@FiTable
public class FieLog {

    private String fieTxMessage;

    private String fieTxLogType;

    public FieLog(String fieTxMessage) {
        setFieTxMessage(fieTxMessage);
        setFieTxLogType(FiMetaLogType.INFOFE.toString());
    }

    public FieLog(String fieTxMessage, FiMetaLogType fiMetaLogType) {
        setFieTxMessage(fieTxMessage);
        setFieTxLogType(fiMetaLogType.toString());
    }

    // Getter and Setter

    public String getFieTxMessage() {
        return fieTxMessage;
    }

    public String getTxMessageNtn() {
        if (fieTxMessage == null) {
            return "";
        }
        return fieTxMessage;
    }

    public void setFieTxMessage(String fieTxMessage) {
        this.fieTxMessage = fieTxMessage;
    }

    public String getFieTxLogType() {
        return fieTxLogType;
    }

    public String getTxLogTypeNtn() {
        if (fieTxLogType == null) {
            return "";
        }
        return fieTxLogType;
    }

    public void setFieTxLogType(String fieTxLogType) {
        this.fieTxLogType = fieTxLogType;
    }

    @Override
    public String toString() {
        return "EntLog{" +
                "txMessage='" + fieTxMessage + '\'' +
                ", txLogType='" + fieTxLogType + '\'' +
                '}';
    }
}
