
package view;

import simu.model.HospitalStatus;

// Defines methods that the Controller can use to communicate with the UI
public interface ISimulatorUI {

	// Gets simulation settings from the View
	public double getTime();

	public long getDelay();

	// Displays simulation results
	public void setEndingTime(double time);

	// Gets the visualisation component
	public IVisualisation getVisualisation();

	// Updates the hospital service point information
	public void updateHospitalDisplay(HospitalStatus status);
}
