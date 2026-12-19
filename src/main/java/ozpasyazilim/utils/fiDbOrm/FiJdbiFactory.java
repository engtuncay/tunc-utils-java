package ozpasyazilim.utils.fiDbOrm;

import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.SqlStatements;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import ozpasyazilim.utils.configmisc.FiConnConfig;
import ozpasyazilim.utils.core.FiException;
import ozpasyazilim.utils.fiLogs.Loghelper;
import ozpasyazilim.utils.fiContainers.Fdr;

public class FiJdbiFactory {

  public static Jdbi createJdbi(FiConnConfig fiConnConfig) {
    return createJdbi(fiConnConfig.getServer(), fiConnConfig.getServerDb(), fiConnConfig.getServerUser(), fiConnConfig.getServerKey());
  }

  public static Jdbi createJdbi(String server, String dbName, String user, String pass) {

    Loghelper.get(getClassi()).debug("createJdbi - Start");
    //Loghelper.get(getClassi()).debug(String.format("server"));
    //Loghelper.get(getClassi()).debug(String.format("Server: %s DbName: %s User: %s Pass: %s",server,dbName,user,pass));

    if (!FiDbUrlHelper.checkDriverClassMicrosoftJdbc()) {
      String message = "Sql Jdbc Sürücü Kütüphanesi bulunamadı.";
      Loghelper.get(FiJdbiFactory.class).error(message);
      return null;
    }

    String url = FiDbUrlHelper.getUrlMicrosoftJdbcSqlServer(server, dbName);

    Jdbi jdbi = null;
    try {
      //Loghelper.get(FiJdbiFactory.class).debug("Jdbi.Create Method");
      jdbi = Jdbi.create(url, user, pass);
      jdbi.installPlugin(new SqlObjectPlugin());
      jdbi.getConfig(SqlStatements.class).setUnusedBindingAllowed(true);
      Loghelper.get(getClassi()).debug("Successfully jdbi is created.");
      return jdbi;
    } catch (Exception ex) {
      Loghelper.get(getClassi()).error(FiException.exTosMain(ex));
    }

    if (jdbi == null) {
      String message = String.format("Server: %s Db: %s için bağlantı bilgilerinde hata var.", (server == null ? "" : server), (dbName == null ? "" : dbName));
      Loghelper.get(getClassi()).error(message);
    }

    Loghelper.get(getClassi()).debug("createJdbi End - null return");
    return null;
  }

  public static Fdr<Jdbi> createJdbiAsFdr(String server, String dbName, String user, String pass) {
    FiConnConfig fiConnConfig = new FiConnConfig();
    fiConnConfig.setServer(server);
    fiConnConfig.setServerDb(dbName);
    fiConnConfig.setServerUser(user);
    fiConnConfig.setServerKey(pass);

    return createJdbiAsFdr(fiConnConfig);
  }

  public static Fdr<Jdbi> createJdbiAsFdr(FiConnConfig fiConnConfig)  {

    Fdr<Jdbi> fdrMain = new Fdr<>();

    Loghelper.get(getClassi()).debug("createJdbi - Start");
    //Loghelper.get(getClassi()).debug(String.format("server"));
    //Loghelper.get(getClassi()).debug(String.format("Server: %s DbName: %s User: %s Pass: %s",server,dbName,user,pass));

    if (!FiDbUrlHelper.checkDriverClassMicrosoftJdbc()) {
      String message = "Sql Jdbc Sürücü Kütüphanesi bulunamadı.";
      Loghelper.get(FiJdbiFactory.class).error(message);
      fdrMain.setMessageForAppend(message);
      fdrMain.setBoResult(false);
      return fdrMain;
    }

    String url = FiDbUrlHelper.getUrlMicrosoftJdbcSqlServer(fiConnConfig.getServer(), fiConnConfig.getServerDb());

    Jdbi jdbi = null;
    try {
      //Loghelper.get(FiJdbiFactory.class).debug("Jdbi.Create Method");
      jdbi = Jdbi.create(url, fiConnConfig.getServerUser(), fiConnConfig.getServerKey());
      jdbi.installPlugin(new SqlObjectPlugin());
      jdbi.getConfig(SqlStatements.class).setUnusedBindingAllowed(true);
      Loghelper.get(getClassi()).debug("Successfully jdbi is created.");
      fdrMain.setBoResult(true);
      fdrMain.setValue(jdbi);
      return fdrMain;
    } catch (Exception ex) {
      Loghelper.get(getClassi()).error(FiException.exTosMain(ex));
      fdrMain.setBoResult(false);
      // exception'da hassas bilgiler olabilir
      //fdrMain.setException(ex);
      return fdrMain;
    }

  }



  private static Class<FiJdbiFactory> getClassi() {
    return FiJdbiFactory.class;
  }

  public static Jdbi createJdbiToMasterDb(String server, String user, String pass) {

    if (!FiDbUrlHelper.checkDriverClassMicrosoftJdbc()) {
      String message = String.format("Sql Sürücü Kütüphanesi bulunamadı.");
      Loghelper.get(FiJdbiFactory.class).error(message);
      return null;
    }

    String url = FiDbUrlHelper.getUrlMicrosoftJdbcSqlServerWoutDb(server);

    Jdbi jdbi = Jdbi.create(url, user, pass);
    jdbi.installPlugin(new SqlObjectPlugin());
    jdbi.getConfig(SqlStatements.class).setUnusedBindingAllowed(true);
    // Configuration implements JdbiConfig --> configuration class'ı olabilir
    if (jdbi == null) {
      String uyari = String.format("Server: %s için bağlantı bilgilerinde hata var.", (server == null ? "" : server));
      Loghelper.get(FiJdbiFactory.class).error(uyari);
      //System.out.println(uyari);
    }

    return jdbi;
  }

}
