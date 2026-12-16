package dao;

import datasource.MariaDbConnection;
import entity.SimulationRun;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves simulation runs to the database and reads them back (DAO = data access object).
 */
public class SimulationRunDao {

	/**
	 * Gets all saved runs, the newest one first.
	 *
	 * @return list of saved runs, empty if there is no database connection
	 */
	public List<SimulationRun> getAllRuns() {
		List<SimulationRun> runs = new ArrayList<>();
		Connection conn = MariaDbConnection.getConnection();
		if (conn == null) {
			return runs;	// no database, so we give back an empty list
		}

		String sql = "SELECT id, simulation_time, arrival_interval, emergency_percentage, "
				+ "total_arrivals, emergency_patients, non_emergency_patients, "
				+ "completed_patients, patients_in_hospital, average_time, "
				+ "registration_utilization, triage_utilization, "
				+ "emergency_utilization, non_emergency_utilization, "
				+ "ambulance_percentage, direct_patients, lab_utilization "
				+ "FROM simulation_run ORDER BY id DESC";

		try {
			Statement s = conn.createStatement();
			ResultSet rs = s.executeQuery(sql);
			while (rs.next()) {
				SimulationRun run = new SimulationRun(
						rs.getInt(1),
						rs.getDouble(2),
						rs.getDouble(3),
						rs.getDouble(4),
						rs.getInt(5),
						rs.getInt(6),
						rs.getInt(7),
						rs.getInt(8),
						rs.getInt(9),
						rs.getDouble(10),
						rs.getDouble(11),
						rs.getDouble(12),
						rs.getDouble(13),
						rs.getDouble(14),
						rs.getDouble(15),
						rs.getInt(16),
						rs.getDouble(17));
				runs.add(run);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return runs;
	}

	/**
	 * Saves one run (the database gives it the id).
	 *
	 * @param run the run to save
	 */
	public void persist(SimulationRun run) {
		Connection conn = MariaDbConnection.getConnection();
		if (conn == null) {
			System.out.println("The result was not saved because there is no database connection.");
			return;
		}

		String sql = "INSERT INTO simulation_run (simulation_time, arrival_interval, emergency_percentage, "
				+ "total_arrivals, emergency_patients, non_emergency_patients, "
				+ "completed_patients, patients_in_hospital, average_time, "
				+ "registration_utilization, triage_utilization, "
				+ "emergency_utilization, non_emergency_utilization, "
				+ "ambulance_percentage, direct_patients, lab_utilization) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setDouble(1, run.getSimulationTime());
			ps.setDouble(2, run.getArrivalInterval());
			ps.setDouble(3, run.getEmergencyPercentage());
			ps.setInt(4, run.getTotalArrivals());
			ps.setInt(5, run.getEmergencyPatients());
			ps.setInt(6, run.getNonEmergencyPatients());
			ps.setInt(7, run.getCompletedPatients());
			ps.setInt(8, run.getPatientsStillInHospital());
			ps.setDouble(9, run.getAverageTimeInHospital());
			ps.setDouble(10, run.getRegistrationUtilization());
			ps.setDouble(11, run.getTriageUtilization());
			ps.setDouble(12, run.getEmergencyUtilization());
			ps.setDouble(13, run.getNonEmergencyUtilization());
			ps.setDouble(14, run.getAmbulancePercentage());
			ps.setInt(15, run.getDirectPatients());
			ps.setDouble(16, run.getLabUtilization());
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
}
