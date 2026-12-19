package ozpasyazilim.utils.fiDbOrm;

import org.jdbi.v3.core.Jdbi;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiContainers.Fdr;

/**
 * Jdbi ile sorgu çalıştıracak Genel Repo
 * <p>
 * Her db ve tablo ile çalışır
 */
public class RepoDdFkbJdbi extends AbsRepoFkbJdbi {

    public RepoDdFkbJdbi(Jdbi jdbi) {
        super(jdbi);
    }

    public Fdr selAll(String txTableName) {
        String sql = FiQugenCls.selectAllSimple(txTableName);
        FiQuery fiQuery = new FiQuery(sql);
        return jdSelectAsFkbList(fiQuery);
    }

    public Fdr<Fkb> checkTable(Fkb fkbParams) {

        String sql = "SELECT CASE WHEN EXISTS (\n" +
            "  SELECT 1 FROM sys.tables WHERE name =  @ddTxTableName AND schema_id = SCHEMA_ID('dbo')\n" +
            "  ) THEN 1\n" +
            "  ELSE 0\n" +
            "  END AS ddLnCount";

        return jdSelectFkbSingleBindMapMain(sql, fkbParams);
    }


}
