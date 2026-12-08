
package controller;

import dao.SimulationRunDao;
import javafx.application.Platform;
import simu.framework.IEngine;
import simu.model.HospitalStatus;
import simu.model.MyEngine;
import view.ISimulatorUI;

public class Controller implements IControllerVtoM, IControllerMtoV {

	private IEngine engine;
	private ISimulatorUI ui;

	public Controller(ISimulatorUI ui) {
		this.ui = ui;
	}

	// Starts a new simulation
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

	// Makes the simulation faster
	@Override
	public void increaseSpeed() {
		engine.setDelay((long) (engine.getDelay() * 0.9));
	}

	// Makes the simulation slower
	@Override
	public void decreaseSpeed() {
		engine.setDelay((long) (engine.getDelay() * 1.10));
	}

	// Pauses the simulation
	@Override
	public void pauseSimulation() {
		engine.setPaused(true);
	}

	// Continues the simulation after a pause
	@Override
	public void resumeSimulation() {
		engine.setPaused(false);
	}

	// Ends the simulation early
	@Override
	public void stopSimulation() {
		engine.stopSimulation();
	}

	// Gets the saved runs from the database and shows them
	@Override
	public void showSavedRuns() {
		ui.showSavedRuns(new SimulationRunDao().getAllRuns());
	}

	// Shows the end time in the window
	@Override
	public void showEndTime(double time) {
		Platform.runLater(() -> ui.setEndingTime(time));
	}

	// Shows a new patient in the drawing
	@Override
	public void visualiseCustomer() {
		Platform.runLater(() -> ui.getVisualisation().newCustomer());
	}

	// Sends the latest hospital numbers to the window
	@Override
	public void updateHospitalDisplay(HospitalStatus status) {
		Platform.runLater(() -> ui.updateHospitalDisplay(status));
	}
}