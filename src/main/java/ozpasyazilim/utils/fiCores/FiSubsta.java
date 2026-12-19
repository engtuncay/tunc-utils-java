package ozpasyazilim.utils.fiCores;

//import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.commons.text.StringSubstitutor;
import ozpasyazilim.utils.fiContainers.Fkb;

public class FiSubsta {

    /**
     * {{namedParameter}} ile değerlerini yer değişitirir
     *
     * @param txTemplate
     * @param fkbParams
     * @return
     */
    public static String replaceParams(String txTemplate, Fkb fkbParams) {
        //StrSubstitutor sub = new StrSubstitutor(fkbParams, "{{", "}}");
        StringSubstitutor sub = new StringSubstitutor(fkbParams, "{{", "}}");
        return sub.replace(txTemplate);
    }


}
