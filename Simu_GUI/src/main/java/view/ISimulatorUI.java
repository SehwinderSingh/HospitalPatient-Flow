
package view;

import entity.SimulationRun;
import simu.model.HospitalStatus;

import java.util.List;

// Methods the controller uses to talk to the window
public interface ISimulatorUI {

	// Get the numbers the user typed
	public double getTime();

	public long getDelay();

	public double getArrivalInterval();

	public double getEmergencyPercentage();

	public double getAmbulancePercentage();

	// Show the results
	public void setEndingTime(double time);

	// Get the drawing
	public IVisualisation getVisualisation();

	// Show the latest hospital numbers
	public void updateHospitalDisplay(HospitalStatus status);

	// Shows the runs saved in the database
	public void showSavedRuns(List<SimulationRun> runs);
}