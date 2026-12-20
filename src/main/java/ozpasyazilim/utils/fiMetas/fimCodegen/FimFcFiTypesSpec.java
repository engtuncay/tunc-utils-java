package ozpasyazilim.utils.fiMetas.fimCodegen;

import ozpasyazilim.utils.fiCores.FiString;

/**
 * {@link FimFcFiTypes} için yardımcı metodlar
 */
public class FimFcFiTypesSpec {


  public static boolean isDouble(String txFieldType) {
    return FiString.equalsAny(txFieldType
        , FimFcFiTypes.fdouble().getValue()
        , FimFcFiTypes.fDecimal().getValue()
        , FimFcFiTypes.fFloat().getValue());
  }

  public static boolean isInteger(String txFieldType) {
    return FiString.equalsAny(txFieldType
        , FimFcFiTypes.fint().getValue()
        , FimFcFiTypes.ftinyint().getValue());
  }

  public static boolean isDate(String txFieldType) {
    return FiString.equalsAny(txFieldType
        , FimFcFiTypes.fdate().getValue()
    );
  }

  public static boolean isBool(String txFieldType) {
    return FiString.equalsAny(txFieldType
        , FimFcFiTypes.fbool().getValue()
        , FimFcFiTypes.fBit().getValue()
    );
  }
}
