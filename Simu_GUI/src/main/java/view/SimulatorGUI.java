
package view;

import java.text.DecimalFormat;
import java.util.List;

import controller.*;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import javafx.scene.Scene;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import simu.framework.Clock;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import simu.model.HospitalStatus;
import entity.SimulationRun;

/**
 * The main window of the simulator (the view).
 * The left side has the settings and buttons, the middle has the hospital
 * drawing and the right side shows the status of each service point and the
 * hospital statistics.
 */
public class SimulatorGUI extends Application implements ISimulatorUI {

	/** The controller that runs the simulation for us */
	private IControllerVtoM controller;

	/** Box for the simulation time */
	private TextField time;

	/** Box for the delay */
	private TextField delay;

	/** Shows the total time when the run ends */
	private Label results;

	/** Text before the simulation time box */
	private Label timeLabel;

	/** Text before the delay box */
	private Label delayLabel;

	/** The "Total time:" text */
	private Label resultLabel;

	/** Box for the average time between arrivals */
	private TextField arrivalInterval;

	/** Box for the emergency % */
	private TextField emergencyPercentage;

	/** Text before the arrival interval box */
	private Label arrivalIntervalLabel;

	/** Text before the emergency % box */
	private Label emergencyPercentageLabel;

	/** Box for how many emergency patients come by ambulance */
	private TextField ambulancePercentage;

	/** Text before the ambulance % box */
	private Label ambulancePercentageLabel;

	/** Shows a message if the user typed something wrong */
	private Label errorLabel;

	/** Shows a message when the simulation is finished */
	private Label finishedLabel;

	/** Shows how far the simulation has gone */
	private Label clockLabel;

	/** Button that starts the simulation */
	private Button startButton;

	/** Button that makes the simulation slower */
	private Button slowButton;

	/** Button that makes the simulation faster */
	private Button speedUpButton;

	/** Button that opens the saved results */
	private Button savedRunsButton;

	/** Button that pauses and continues the simulation */
	private Button pauseButton;

	/** Button that ends the simulation early */
	private Button stopButton;

	/** True when the simulation is paused */
	private boolean isPaused = false;

	/** True when the user pressed Stop */
	private boolean stoppedByUser = false;

	/** The drawing area */
	private IVisualisation display;

	/** Look of the boxes: white with a light red border */
	private static final String BOX_STYLE =
			"-fx-background-color: white; " +
			"-fx-background-radius: 5; " +
			"-fx-border-color: #f4b6b6; " +
			"-fx-border-radius: 5;";

	/** Light red colour for the titles */
	private static final javafx.scene.paint.Color TITLE_COLOR =
			javafx.scene.paint.Color.web("#d9534f");

	/** The same drawing, so we can call drawHospital() */
	private HospitalVisualisation hospitalVisualisation;

	/** Texts for the five service points */
	private Label[] servicePointStatus = new Label[5];

	/** Statistics text: total arrivals */
	private Label totalArrivalsLabel;

	/** Statistics text: emergency patients */
	private Label emergencyPatientsLabel;

	/** Statistics text: ambulance patients */
	private Label directPatientsLabel;

	/** Statistics text: non-emergency patients */
	private Label nonEmergencyPatientsLabel;

	/** Statistics text: completed patients */
	private Label completedPatientsLabel;

	/** Statistics text: completed emergency patients */
	private Label emergencyCompletedPatientsLabel;

	/** Statistics text: completed non-emergency patients */
	private Label nonEmergencyCompletedPatientsLabel;

	/** Statistics text: patients still in the hospital */
	private Label patientsStillInHospitalLabel;

	/** Statistics text: average time in the hospital */
	private Label averageTimeLabel;

	/**
	 * Runs before the window opens and creates the controller.
	 */
	@Override
	public void init() {

		Trace.setTraceLevel(Level.INFO);

		controller = new Controller(this);
	}

	/**
	 * Builds the window and shows it.
	 *
	 * @param primaryStage the main window
	 */
	@Override
	public void start(Stage primaryStage) {

		try {

			// Close the whole program when the window is closed
			primaryStage.setOnCloseRequest(t -> {
				Platform.exit();
				System.exit(0);
			});

			primaryStage.setTitle("Hospital Patient Flow Simulation");

			// Buttons

			startButton = new Button("Start simulation");

			startButton.setOnAction(event -> {

				// only start if the numbers are ok
				if (inputsAreValid()) {

					finishedLabel.setText("");
					stoppedByUser = false;

					controller.startSimulation();

					// the inputs can not be changed while it runs
					setRunning(true);
				}
			});

			startButton.setStyle("-fx-base: #2e8b57; -fx-font-weight: bold;");

			slowButton = new Button("Slow down");

			slowButton.setOnAction(e -> controller.decreaseSpeed());

			speedUpButton = new Button("Speed up");

			speedUpButton.setOnAction(e -> controller.increaseSpeed());

			// Pause button: pauses, then the same button continues
			pauseButton = new Button("Pause");

			pauseButton.setOnAction(e -> {

				if (isPaused) {
					controller.resumeSimulation();
					pauseButton.setText("Pause");
					finishedLabel.setText("");
					isPaused = false;
				} else {
					controller.pauseSimulation();
					pauseButton.setText("Resume");
					finishedLabel.setText("Paused. Press Resume to continue.");
					isPaused = true;
				}
			});

			// Stop button: ends the run now, the results so far are saved
			stopButton = new Button("Stop");

			stopButton.setStyle("-fx-base: #c0392b; -fx-font-weight: bold;");

			stopButton.setOnAction(e -> {
				stoppedByUser = true;
				controller.stopSimulation();
			});

			savedRunsButton = new Button("Show saved results");

			savedRunsButton.setOnAction(e -> controller.showSavedRuns());

			// Input boxes

			timeLabel = new Label("Simulation time:");

			timeLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			time = new TextField("1000");

			time.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			time.setPrefWidth(150);

			delayLabel = new Label("Delay:");

			delayLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			delay = new TextField("50");

			delay.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			delay.setPrefWidth(150);

			arrivalIntervalLabel = new Label("Arrival interval:");

			arrivalIntervalLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			arrivalInterval = new TextField("15");

			arrivalInterval.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			arrivalInterval.setPrefWidth(150);

			emergencyPercentageLabel = new Label("Emergency %:");

			emergencyPercentageLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			emergencyPercentage = new TextField("20");

			emergencyPercentage.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			emergencyPercentage.setPrefWidth(150);

			ambulancePercentageLabel = new Label("Ambulance %:");

			ambulancePercentageLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			ambulancePercentage = new TextField("50");

			ambulancePercentage.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			ambulancePercentage.setPrefWidth(150);

			// Result text

			resultLabel = new Label("Total time:");

			resultLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			results = new Label();

			results.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			results.setPrefWidth(150);

			// Put the inputs and buttons in a grid

			GridPane grid = new GridPane();

			grid.setVgap(10);
			grid.setHgap(5);

			// Add the input boxes
			grid.add(timeLabel, 0, 0);
			grid.add(time, 1, 0);

			grid.add(delayLabel, 0, 1);
			grid.add(delay, 1, 1);

			grid.add(arrivalIntervalLabel, 0, 2);
			grid.add(arrivalInterval, 1, 2);

			grid.add(emergencyPercentageLabel, 0, 3);
			grid.add(emergencyPercentage, 1, 3);

			// Add the result text
			grid.add(ambulancePercentageLabel, 0, 4);
			grid.add(ambulancePercentage, 1, 4);

			// Add the result text
			grid.add(resultLabel, 0, 5);
			grid.add(results, 1, 5);

			// Title for the settings box
			Label settingsTitle = new Label("Settings");

			settingsTitle.setTextFill(TITLE_COLOR);

			settingsTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 16)
			);

			// Put the title and the inputs in one box with a border
			VBox settingsBox = new VBox(10, settingsTitle, grid);

			settingsBox.setPadding(new Insets(10));

			settingsBox.setStyle(BOX_STYLE);

			// These buttons can only be used while it runs
			speedUpButton.setDisable(true);
			slowButton.setDisable(true);
			pauseButton.setDisable(true);
			stopButton.setDisable(true);

			// Start, speed up and slow down in one row
			HBox buttonRow = new HBox(10, startButton, speedUpButton, slowButton);

			// Pause and stop in the next row
			HBox pauseStopRow = new HBox(10, pauseButton, stopButton);

			errorLabel = new Label();
			errorLabel.setTextFill(javafx.scene.paint.Color.RED);
			errorLabel.setWrapText(true);
			errorLabel.setMaxWidth(320);

			finishedLabel = new Label();
			finishedLabel.setTextFill(javafx.scene.paint.Color.GREEN);
			finishedLabel.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 14)
			);
			finishedLabel.setWrapText(true);
			finishedLabel.setMaxWidth(320);

			// The whole left side
			VBox leftPanel = new VBox(
					15,
					settingsBox,
					buttonRow,
					pauseStopRow,
					savedRunsButton,
					finishedLabel,
					errorLabel
			);

			// The hospital drawing

			hospitalVisualisation = new HospitalVisualisation(750, 480);
			display = hospitalVisualisation;

			// Text above the drawing that shows the time
			clockLabel = new Label("Time: 0.0");

			clockLabel.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 16)
			);

			// Time text and drawing under each other
			VBox middlePanel = new VBox(
					10,
					clockLabel,
					(Canvas) display
			);

			// Panel on the right side

			VBox hospitalPanel = new VBox(15);

			hospitalPanel.setPadding(new Insets(15));
			hospitalPanel.setAlignment(Pos.TOP_LEFT);
			hospitalPanel.setPrefWidth(320);

			// Title of the panel
			Label hospitalTitle = new Label("Hospital Status");

			hospitalTitle.setTextFill(TITLE_COLOR);

			hospitalTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 20)
			);

			// Names of the five service points
			String[] servicePointNames = {
					"1. Registration",
					"2. Triage",
					"3. Emergency Treatment",
					"4. Non-emergency Treatment",
					"5. Lab Tests"
			};

			// Box for the five service points
			VBox servicePointsPanel = new VBox(10);

			// Make a box for each service point
			for (int i = 0; i < 5; i++) {

				Label title = new Label(servicePointNames[i]);

				title.setTextFill(TITLE_COLOR);

				title.setFont(
						Font.font("Tahoma", FontWeight.BOLD, 14)
				);

				// Text before the simulation starts
				servicePointStatus[i] = new Label(
						"In queue: 0 | Waiting: 0 | Serving: None"
				);

				// Let the text go on two lines
				servicePointStatus[i].setWrapText(true);

				servicePointStatus[i].setMinWidth(260);
				servicePointStatus[i].setPrefWidth(280);

				// make the box tall enough for both lines
				servicePointStatus[i].setMinHeight(Region.USE_PREF_SIZE);

				// Create a box for the service point
				VBox servicePointBox = new VBox(
						5,
						title,
						servicePointStatus[i]
				);

				servicePointBox.setPadding(new Insets(8));

				servicePointBox.setStyle(BOX_STYLE);

				servicePointsPanel.getChildren().add(servicePointBox);
			}

			// Statistics

			Label statisticsTitle = new Label("Hospital Statistics");

			statisticsTitle.setTextFill(TITLE_COLOR);

			statisticsTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 16)
			);

			// Statistic texts
			totalArrivalsLabel = new Label("Total Arrivals: 0");

			emergencyPatientsLabel = new Label(
					"Emergency Patients: 0"
			);

			// Emergency patients who came by ambulance
			directPatientsLabel = new Label(
					"Direct (ambulance) Patients: 0"
			);

			nonEmergencyPatientsLabel = new Label(
					"Non-emergency Patients: 0"
			);

			completedPatientsLabel = new Label(
					"Completed Patients: 0"
			);

			// How many finished each treatment
			emergencyCompletedPatientsLabel = new Label(
					"Emergency Completed Patients: 0"
			);

			nonEmergencyCompletedPatientsLabel = new Label(
					"Non-emergency Completed Patients: 0"
			);

			// Patients still in the hospital
			patientsStillInHospitalLabel = new Label(
					"Patients Still in Hospital: 0"
			);

			averageTimeLabel = new Label(
					"Average Time in Hospital: 0.00"
			);

			// Put the statistics under each other
			VBox statisticsPanel = new VBox(
					4,
					statisticsTitle,
					totalArrivalsLabel,
					emergencyPatientsLabel,
					directPatientsLabel,
					nonEmergencyPatientsLabel,
					completedPatientsLabel,
					emergencyCompletedPatientsLabel,
					nonEmergencyCompletedPatientsLabel,
					patientsStillInHospitalLabel,
					averageTimeLabel
			);

			statisticsPanel.setPadding(new Insets(10));

			statisticsPanel.setStyle(BOX_STYLE);

			// Put the right side panels together

			hospitalPanel.getChildren().addAll(
					hospitalTitle,
					servicePointsPanel,
					statisticsPanel
			);

			// Main layout: left, middle and right

			HBox hBox = new HBox();

			hBox.setPadding(new Insets(15, 12, 15, 12));
			hBox.setSpacing(15);
			hBox.setAlignment(Pos.TOP_LEFT);

			// White background for the whole window
			hBox.setStyle("-fx-background-color: white;");

			// Add the three parts to the window
			hBox.getChildren().addAll(
					leftPanel,
					middlePanel,
					hospitalPanel
			);

			// Show the window

			Scene scene = new Scene(hBox);

			primaryStage.setScene(scene);
			primaryStage.setTitle("Hospital Patient Flow Simulation");

			primaryStage.show();

		} catch (Exception e) {

			e.printStackTrace();
		}
	}


	/**
	 * Checks that all the boxes have sensible numbers.
	 * If something is wrong we show a red message and do not start.
	 *
	 * @return true if all the numbers are ok
	 */
	private boolean inputsAreValid() {

		try {
			double simTime = Double.parseDouble(time.getText());
			long delayTime = Long.parseLong(delay.getText());
			double interval = Double.parseDouble(arrivalInterval.getText());
			double emergency = Double.parseDouble(emergencyPercentage.getText());
			double ambulance = Double.parseDouble(ambulancePercentage.getText());

			if (ambulance < 0 || ambulance > 100) {
				errorLabel.setText("Ambulance % must be between 0 and 100.");
				return false;
			}

			if (simTime <= 0) {
				errorLabel.setText("Simulation time must be more than 0.");
				return false;
			}
			if (delayTime < 0) {
				errorLabel.setText("Delay can not be negative.");
				return false;
			}
			if (interval <= 0) {
				errorLabel.setText("Arrival interval must be more than 0.");
				return false;
			}
			if (emergency < 0 || emergency > 100) {
				errorLabel.setText("Emergency % must be between 0 and 100.");
				return false;
			}

		} catch (NumberFormatException e) {
			errorLabel.setText("Please type numbers only. Delay must be a whole number.");
			return false;
		}

		errorLabel.setText("");
		return true;
	}

	/**
	 * Returns the simulation time entered by the user.
	 *
	 * @return simulation time
	 */
	@Override
	public double getTime() {

		return Double.parseDouble(time.getText());
	}

	/**
	 * Returns the delay entered by the user.
	 *
	 * @return delay in milliseconds
	 */
	@Override
	public long getDelay() {

		return Long.parseLong(delay.getText());
	}

	/**
	 * Returns the average time between arrivals entered by the user.
	 *
	 * @return arrival interval
	 */
	@Override
	public double getArrivalInterval() {

		return Double.parseDouble(arrivalInterval.getText());
	}

	/**
	 * Returns the emergency % typed by the user.
	 *
	 * @return emergency patients in percent
	 */
	@Override
	public double getEmergencyPercentage() {

		return Double.parseDouble(emergencyPercentage.getText());
	}

	/**
	 * Returns the ambulance % typed by the user.
	 *
	 * @return ambulance patients in percent
	 */
	@Override
	public double getAmbulancePercentage() {

		return Double.parseDouble(ambulancePercentage.getText());
	}

	/**
	 * Shows the end time and a message that the run is finished.
	 *
	 * @param time the time when the simulation ended
	 */
	@Override
	public void setEndingTime(double time) {

		DecimalFormat formatter = new DecimalFormat("#0.00");

		this.results.setText(formatter.format(time));

		// Show the end time above the drawing too
		clockLabel.setText("Time: " + formatter.format(time) + " (finished)");

		// Simulation has ended, a new one can be started
		setRunning(false);

		if (stoppedByUser) {
			finishedLabel.setText("Simulation stopped early. The results so far are saved.");
		} else {
			finishedLabel.setText("Simulation finished. Click \"Show saved results\" to compare runs.");
		}
	}

	/**
	 * Locks or unlocks the inputs and buttons.
	 *
	 * @param running true means the simulation is going on
	 */
	private void setRunning(boolean running) {

		startButton.setDisable(running);

		time.setDisable(running);
		delay.setDisable(running);
		arrivalInterval.setDisable(running);
		emergencyPercentage.setDisable(running);
		ambulancePercentage.setDisable(running);

		speedUpButton.setDisable(!running);
		slowButton.setDisable(!running);
		pauseButton.setDisable(!running);
		stopButton.setDisable(!running);

		// a new run always starts unpaused
		isPaused = false;
		pauseButton.setText("Pause");
	}

	/**
	 * Returns the drawing.
	 *
	 * @return the hospital drawing
	 */
	@Override
	public IVisualisation getVisualisation() {

		return display;
	}


	/**
	 * Updates everything on the right side and the drawing.
	 *
	 * @param status the latest numbers of the hospital
	 */
	@Override
	public void updateHospitalDisplay(HospitalStatus status) {

		// Get the latest numbers
		int[] queueSizes = status.getQueueSizes();

		int[] waitingCounts = status.getWaitingCounts();

		int[] currentPatientIds = status.getCurrentPatientIds();

		double[] utilizations = status.getUtilizations();
		double[] averageServiceTimes = status.getAverageServiceTimes();
		double[] averageTimesHere = status.getAverageTimesHere();

		// Update the hospital drawing
		hospitalVisualisation.drawHospital(status);

		// Show the current time and the end time
		clockLabel.setText(
				String.format("Time: %.1f / %.0f", Clock.getInstance().getTime(), getTime())
		);

		// Update the five service points
		for (int i = 0; i < 5; i++) {

			// Is someone being served
			String servingPatient;

			if (currentPatientIds[i] == 0) {

				servingPatient = "None";

			} else {

				servingPatient = "Patient #" + currentPatientIds[i];
			}

			// Show the queue and the results of this point
			servicePointStatus[i].setText(
					"In queue: " + queueSizes[i]
							+ " | Waiting: " + waitingCounts[i]
							+ " | Serving: " + servingPatient
							+ "\n" + String.format("Busy: %.0f %% | Avg service: %.1f | Avg time here: %.1f",
							utilizations[i], averageServiceTimes[i], averageTimesHere[i])
			);
		}

		// Update the statistics

		// Update the total number of patient arrivals
		totalArrivalsLabel.setText(
				"Total Arrivals: " + status.getTotalArrivals()
		);

		// Update the number of emergency patients
		emergencyPatientsLabel.setText(
				"Emergency Patients: " + status.getEmergencyPatients()
		);

		// Update the number of ambulance patients
		directPatientsLabel.setText(
				"Direct (ambulance) Patients: " + status.getDirectPatients()
		);

		// Update the number of non-emergency patients
		nonEmergencyPatientsLabel.setText(
				"Non-emergency Patients: " + status.getNonEmergencyPatients()
		);

		// Update the total number of completed patients
		completedPatientsLabel.setText(
				"Completed Patients: " + status.getCompletedPatients()
		);

		// Update the number of completed emergency patients
		emergencyCompletedPatientsLabel.setText(
				"Emergency Completed Patients: "
						+ status.getEmergencyCompletedPatients()
		);

		// Update the number of completed non-emergency patients
		nonEmergencyCompletedPatientsLabel.setText(
				"Non-emergency Completed Patients: "
						+ status.getNonEmergencyCompletedPatients()
		);

		// Update the number of patients still in the hospital
		patientsStillInHospitalLabel.setText(
				"Patients Still in Hospital: "
						+ status.getPatientsStillInHospital()
		);

		// Update the average time spent in the hospital
		averageTimeLabel.setText(
				String.format(
						"Average Time in Hospital: %.2f",
						status.getAverageTimeInHospital()
				)
		);
	}


	/**
	 * Opens a new window with a table of all saved runs.
	 *
	 * @param runs the saved runs, newest first
	 */
	@Override
	public void showSavedRuns(List<SimulationRun> runs) {

		TableView<SimulationRun> table = new TableView<>();

		table.getColumns().add(createColumn("Run", "id"));
		table.getColumns().add(createColumn("Sim. time", "simulationTime"));
		table.getColumns().add(createColumn("Interval", "arrivalInterval"));
		table.getColumns().add(createColumn("Emergency %", "emergencyPercentage"));
		table.getColumns().add(createColumn("Arrivals", "totalArrivals"));
		table.getColumns().add(createColumn("Emergency", "emergencyPatients"));
		table.getColumns().add(createColumn("Non-emergency", "nonEmergencyPatients"));
		table.getColumns().add(createColumn("Completed", "completedPatients"));
		table.getColumns().add(createColumn("Still inside", "patientsStillInHospital"));
		table.getColumns().add(createColumn("Avg time", "averageTimeInHospital"));
		table.getColumns().add(createColumn("Reg. busy %", "registrationUtilization"));
		table.getColumns().add(createColumn("Triage busy %", "triageUtilization"));
		table.getColumns().add(createColumn("Emerg. busy %", "emergencyUtilization"));
		table.getColumns().add(createColumn("Non-emerg. busy %", "nonEmergencyUtilization"));
		table.getColumns().add(createColumn("Ambulance %", "ambulancePercentage"));
		table.getColumns().add(createColumn("Direct", "directPatients"));
		table.getColumns().add(createColumn("Lab busy %", "labUtilization"));

		table.getItems().addAll(runs);

		Label title = new Label("Saved simulation runs (inputs and results)");

		title.setFont(
				Font.font("Tahoma", FontWeight.BOLD, 16)
		);

		if (runs.isEmpty()) {
			title.setText("No saved runs found (check the database connection)");
		}

		VBox box = new VBox(10, title, table);

		box.setPadding(new Insets(15));

		Stage stage = new Stage();

		stage.setTitle("Saved results");
		stage.setScene(new Scene(box, 1500, 450));
		stage.show();
	}

	/**
	 * Makes one column for the saved results table.
	 *
	 * @param title the column title
	 * @param field the name of the SimulationRun field shown in the column
	 * @return the column
	 */
	private TableColumn<SimulationRun, Object> createColumn(String title, String field) {

		TableColumn<SimulationRun, Object> column = new TableColumn<>(title);

		column.setCellValueFactory(new PropertyValueFactory<>(field));

		return column;
	}


	/**
	 * Starts the JavaFX program.
	 *
	 * @param args not used
	 */
	public static void main(String[] args) {

		launch(args);
	}
}