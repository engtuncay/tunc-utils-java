package ozpasyazilim.utils.javafx.gui.fxcomponents;

import ozpasyazilim.utils.fiCores.FiString;

/**
 * Db Data ile ilgili işlemler
 */
public class FiDbDataHelper {


    /**
     *
     * Gelen değeri , sql sorgusunu yazılabilecek şekle getirir, örneğin stringi tırnak içerisine alır.
     *
     * @param objValue
     * @param dataType
     * @return
     */
    public static String getSqlValueWithQuote(Object objValue, String dataType) {

        if (objValue == null) return "null";

        // Sayısal değerler aynı şekilde verilir
        if (FiString.equalsAny(dataType, "tinyint", "smallint", "int", "float", "double")) {
            return objValue.toString();
        }

        // Text değerler çift tırnak içinde verilir
        if (FiString.equalsAny(dataType, "nvarchar", "varchar")) {
            return "'" + objValue + "'";
        }

        if (FiString.equalsAny(dataType, "datetime")) {
            return "'" + objValue + "'";
        }

        return "NaN";
    }
}
