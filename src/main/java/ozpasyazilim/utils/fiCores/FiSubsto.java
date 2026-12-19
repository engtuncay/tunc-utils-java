package ozpasyazilim.utils.fiCores;

import org.apache.commons.text.StringSubstitutor;
import ozpasyazilim.utils.fiContainers.Fkb;

public class FiSubsto {

    /**
     * ${namedParameter} ile değerlerini yer değişitirir
     *
     * @param txTemplate template
     * @param fkbParams params
     * @return String replaced text
     */
    public static String replaceParams(String txTemplate, Fkb fkbParams) {
        StringSubstitutor sub = new StringSubstitutor(fkbParams);
        return sub.replace(txTemplate);
    }


}
