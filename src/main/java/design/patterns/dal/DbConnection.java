package design.patterns.dal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import design.patterns.utils.ConfigReader;

public final class DbConnection {

	private static Connection connection;

	private DbConnection() {
	}

	public static synchronized Connection getConnection() {
		try {
			if (connection == null || connection.isClosed()) {
				
				String driverClass = ConfigReader.getConfigProperty("driver.class");
				String driverName = ConfigReader.getConfigProperty("driver.name");
				String dbName = ConfigReader.getConfigProperty("db.name");

				Class.forName(driverClass);

				connection = DriverManager.getConnection(
						"jdbc:" + driverName + "://localhost/" + dbName + "?sslMode=trust",
						"root", "");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return connection;
	}

	public static synchronized void close() throws SQLException {
		if (connection != null && !connection.isClosed()) {
			connection.close();
		}
	}
}