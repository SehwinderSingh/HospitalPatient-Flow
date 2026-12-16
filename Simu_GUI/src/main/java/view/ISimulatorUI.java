
package view;

import entity.SimulationRun;
import simu.model.HospitalStatus;

import java.util.List;

/**
 * Methods the controller uses to talk to the window.
 */
public interface ISimulatorUI {

	/**
	 * Returns the simulation time the user typed.
	 *
	 * @return simulation time
	 */
	public double getTime();

	/**
	 * Returns the delay the user typed.
	 *
	 * @return delay in milliseconds
	 */
	public long getDelay();

	/**
	 * Returns the average time between arrivals the user typed.
	 *
	 * @return arrival interval
	 */
	public double getArrivalInterval();

	/**
	 * Returns the emergency percentage the user typed.
	 *
	 * @return emergency patients in percent (0 - 100)
	 */
	public double getEmergencyPercentage();

	/**
	 * Returns the ambulance percentage the user typed.
	 *
	 * @return ambulance patients in percent of emergency patients (0 - 100)
	 */
	public double getAmbulancePercentage();

	/**
	 * Shows the end time of the simulation.
	 *
	 * @param time the time when the simulation ended
	 */
	public void setEndingTime(double time);

	/**
	 * Returns the hospital drawing.
	 *
	 * @return the drawing
	 */
	public IVisualisation getVisualisation();

	/**
	 * Shows the latest hospital numbers.
	 *
	 * @param status the latest numbers of the hospital
	 */
	public void updateHospitalDisplay(HospitalStatus status);

	/**
	 * Shows the runs saved in the database.
	 *
	 * @param runs the saved runs, newest first
	 */
	public void showSavedRuns(List<SimulationRun> runs);
}
