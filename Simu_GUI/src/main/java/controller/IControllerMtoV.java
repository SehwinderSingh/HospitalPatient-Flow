package controller;

import simu.model.HospitalStatus;

/**
 * Methods the simulation uses to talk to the window through the controller.
 */
public interface IControllerMtoV {

	/**
	 * Shows the end time of the simulation in the window.
	 *
	 * @param time the time when the simulation ended
	 */
	public void showEndTime(double time);

	/**
	 * Shows a new patient arriving in the drawing.
	 */
	public void visualiseCustomer();

	/**
	 * Sends the hospital numbers to the window.
	 *
	 * @param status the latest numbers of the hospital
	 */
	public void updateHospitalDisplay(HospitalStatus status);
}
