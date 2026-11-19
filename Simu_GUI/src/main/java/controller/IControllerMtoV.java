
package controller;

import simu.model.HospitalStatus;

// Defines communication from Model to View
public interface IControllerMtoV {

	public void showEndTime(double time);

	public void visualiseCustomer();

	// Sends hospital service point information to the View
	public void updateHospitalDisplay(HospitalStatus status);
}
