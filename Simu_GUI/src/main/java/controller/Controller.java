
package controller;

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
		engine = new MyEngine(this);
		engine.setSimulationTime(ui.getTime());
		engine.setDelay(ui.getDelay());

		ui.getVisualisation().clearDisplay();

		((Thread) engine).start();
	}

	// Increases the simulation speed
	@Override
	public void increaseSpeed() {
		engine.setDelay((long) (engine.getDelay() * 0.9));
	}

	// Decreases the simulation speed
	@Override
	public void decreaseSpeed() {
		engine.setDelay((long) (engine.getDelay() * 1.10));
	}

	// Updates the ending simulation time in the GUI
	@Override
	public void showEndTime(double time) {
		Platform.runLater(() -> ui.setEndingTime(time));
	}

	// Updates the original customer visualisation
	@Override
	public void visualiseCustomer() {
		Platform.runLater(() -> ui.getVisualisation().newCustomer());
	}

	// Sends the latest hospital status from the Model to the View
	@Override
	public void updateHospitalDisplay(HospitalStatus status) {
		Platform.runLater(() -> ui.updateHospitalDisplay(status));
	}
}
