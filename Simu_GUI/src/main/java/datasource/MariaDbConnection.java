package datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Makes the connection to our database. We make it only once and then use the same one.
public class MariaDbConnection {

	private static Connection conn = null;

	public static Connection getConnection() {
		if (conn == null) {
			// no connection yet, so make one
			try {
				conn = DriverManager.getConnection(
						"jdbc:mariadb://localhost:3306/hospital_sim?user=appuser&password=password");
			} catch (SQLException e) {
				System.out.println("Could not connect to the database.");
				e.printStackTrace();
			}
		}
		return conn;
	}

	public static void terminate() {
		try {
			if (conn != null) {
				conn.close();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
