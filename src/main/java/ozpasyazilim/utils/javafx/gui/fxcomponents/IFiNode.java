package ozpasyazilim.utils.javafx.gui.fxcomponents;

import ozpasyazilim.utils.fiAnnotations.FiExpiremental;
import ozpasyazilim.utils.fiDbOrm.OzColType;

/**
 * Custom componentlerde kullanılacak ortak metodlar
 * <p>
 * Örnek Custom Componentler {@link FxTextFieldBtn}
 * <p>
 * IFxNode interface kullanan bir component ise degeri kendi metodundan alınır.
 * <p>
 * {@code ifxNode1.getCompValueByColType(ozColType) }
 */
public interface IFiNode {

    Object getCompValue();

    void setCompValue(Object objValue);

    OzColType getCompValueType();

    void setCompValueType(OzColType ozColType);

    Boolean getBoInvalidData();

    /**
     * OzColType göre çevrim yaparak döndürür
     *
     * @return
     */
    Object getCompValueByColType();

    /**
     * sonradan kaldırılacak , coltype getCompValueType dan alıacak
     *
     * @param ozColType
     * @return
     */
    @Deprecated
    @FiExpiremental
    Object getCompValueByColType(OzColType ozColType);

}
