package controller;

/**
 * Methods the window uses to control the simulation through the controller.
 */
public interface IControllerVtoM {

	/**
	 * Starts a new simulation with the values typed in the window.
	 */
	public void startSimulation();

	/**
	 * Makes the simulation faster.
	 */
	public void increaseSpeed();

	/**
	 * Makes the simulation slower.
	 */
	public void decreaseSpeed();

	/**
	 * Shows the runs that are saved in the database.
	 */
	public void showSavedRuns();

	/**
	 * Pauses the simulation.
	 */
	public void pauseSimulation();

	/**
	 * Continues the simulation after a pause.
	 */
	public void resumeSimulation();

	/**
	 * Ends the simulation early. The results so far are saved.
	 */
	public void stopSimulation();
}
