package controller;

import dao.SimulationRunDao;
import javafx.application.Platform;
import simu.framework.IEngine;
import simu.model.HospitalStatus;
import simu.model.MyEngine;
import view.ISimulatorUI;

/**
 * The controller connects the window (view) and the simulation (model).
 * The window calls it when a button is pressed, and the engine calls it
 * when there is something new to show.
 */
public class Controller implements IControllerVtoM, IControllerMtoV {

	/** The simulation engine of the current run */
	private IEngine engine;

	/** The window */
	private ISimulatorUI ui;

	/**
	 * Creates the controller.
	 *
	 * @param ui the window that this controller works with
	 */
	public Controller(ISimulatorUI ui) {
		this.ui = ui;
	}

	/**
	 * Starts a new simulation with the values the user typed.
	 * The engine runs in its own thread so the window does not freeze.
	 */
	@Override
	public void startSimulation() {

		engine = new MyEngine(
				this,
				ui.getArrivalInterval(),
				ui.getEmergencyPercentage() / 100,
				ui.getAmbulancePercentage() / 100
		);

		engine.setSimulationTime(ui.getTime());
		engine.setDelay(ui.getDelay());

		ui.getVisualisation().clearDisplay();

		((Thread) engine).start();
	}

	/**
	 * Makes the simulation faster (10 % shorter delay).
	 */
	@Override
	public void increaseSpeed() {
		engine.setDelay((long) (engine.getDelay() * 0.9));
	}

	/**
	 * Makes the simulation slower (10 % longer delay).
	 */
	@Override
	public void decreaseSpeed() {
		engine.setDelay((long) (engine.getDelay() * 1.10));
	}

	/**
	 * Pauses the simulation.
	 */
	@Override
	public void pauseSimulation() {
		engine.setPaused(true);
	}

	/**
	 * Continues the simulation after a pause.
	 */
	@Override
	public void resumeSimulation() {
		engine.setPaused(false);
	}

	/**
	 * Ends the simulation early.
	 */
	@Override
	public void stopSimulation() {
		engine.stopSimulation();
	}

	/**
	 * Gets the saved runs from the database and shows them.
	 */
	@Override
	public void showSavedRuns() {
		ui.showSavedRuns(new SimulationRunDao().getAllRuns());
	}

	/**
	 * Shows the end time in the window.
	 * Platform.runLater is used because the window can only be changed in the JavaFX thread.
	 *
	 * @param time the time when the simulation ended
	 */
	@Override
	public void showEndTime(double time) {
		Platform.runLater(() -> ui.setEndingTime(time));
	}

	/**
	 * Shows a new patient in the drawing.
	 */
	@Override
	public void visualiseCustomer() {
		Platform.runLater(() -> ui.getVisualisation().newCustomer());
	}

	/**
	 * Sends the latest hospital numbers to the window.
	 *
	 * @param status the latest numbers of the hospital
	 */
	@Override
	public void updateHospitalDisplay(HospitalStatus status) {
		Platform.runLater(() -> ui.updateHospitalDisplay(status));
	}
}
