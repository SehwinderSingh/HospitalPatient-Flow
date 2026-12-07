
package controller;

import simu.model.HospitalStatus;

// Methods the simulation uses to talk to the window
public interface IControllerMtoV {

	public void showEndTime(double time);

	public void visualiseCustomer();

	// Sends the hospital numbers to the window
	public void updateHospitalDisplay(HospitalStatus status);
}
