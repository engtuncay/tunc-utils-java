package ozpasyazilim.utils.fiDbOrm;

import ozpasyazilim.utils.fiCores.FiException;
import ozpasyazilim.utils.fiLogs.Loghelper;

public class FiDbUrlHelper {

	public static Boolean checkDriverClassMicrosoftJdbc(){

		String driverClass = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

		try {
			Class.forName(driverClass);
		} catch (ClassNotFoundException e) {
			System.out.println("ERROR: Sürücü Yüklenemedi");
			Loghelper.get(FiDbUrlHelper.class).error("Hata :" + FiException.exTosMain(e));
			return false;
		}

		return true;
	}

	public static Boolean checkDriverClassJtdsSqlServer(){

		String driverClass = "net.sourceforge.jtds.jdbc.Driver";

		try {
			Class.forName(driverClass);
		} catch (ClassNotFoundException e) {
			Loghelper.get(FiDbUrlHelper.class).error("Hata :" + FiException.exTosMain(e));
			System.out.println("ERROR: Sürücü Yüklenemedi");
			return false;
		}

		return true;

	}

	public static String getUrlMicrosoftJdbcSqlServer(String server, String dbName) {
		return String.format("jdbc:sqlserver://%s;databaseName=%s;autoCommit=false;trustServerCertificate=true",server,dbName);
		// trustServerCertificate parametresi eklendi, SSL hatası önlenir
	}

	public static String getUrlMicrosoftJdbcSqlServerWoutDb(String server) {
		return String.format("jdbc:sqlserver://%s;autoCommit=false;trustServerCertificate=true",server);

		// tls hatası engellemek için denendi
		// ;encrypt=true;trustServerCertificate=true
	}

	public static String getUrlMicrosoftJdbcSqlServerWithUserAndPass(String server, String dbName, String user, String pass) {
		return String.format("jdbc:sqlserver://%s;databaseName=%s;autoCommit=false;encrypt=true;trustServerCertificate=true;user=%s;password=%s",server,dbName,user,pass); //
	}

	public static String getUrlJtdsSqlServer(String server, String dbName) {
		return String.format("jdbc:jtds:sqlserver://%s/%s;autoCommit=false;",server,dbName);
	}

}
