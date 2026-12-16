package datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Makes the connection to our database. We make it only once and then use the same one.
 */
public class MariaDbConnection {

	/** The database connection, null until it is made */
	private static Connection conn = null;

	/**
	 * Returns the connection to the hospital_sim database.
	 * Makes the connection the first time it is needed.
	 *
	 * @return the connection, or null if the database could not be reached
	 */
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

	/**
	 * Closes the database connection.
	 */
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
