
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

import simu.framework.Trace;
import simu.framework.Trace.Level;
import simu.model.HospitalStatus;
import entity.SimulationRun;

// The main window of the simulator
public class SimulatorGUI extends Application implements ISimulatorUI {

	// The controller that runs the simulation for us
	private IControllerVtoM controller;

	// Boxes for the user's numbers and the result text
	private TextField time;
	private TextField delay;
	private Label results;

	private Label timeLabel;
	private Label delayLabel;
	private Label resultLabel;

	// Boxes for the arrival interval and emergency %
	private TextField arrivalInterval;
	private TextField emergencyPercentage;

	private Label arrivalIntervalLabel;
	private Label emergencyPercentageLabel;

	// Shows a message if the user typed something wrong
	private Label errorLabel;

	// Buttons
	private Button startButton;
	private Button slowButton;
	private Button speedUpButton;
	private Button savedRunsButton;

	// The drawing area
	private IVisualisation display;

	// The same drawing, so we can call drawHospital()
	private HospitalVisualisation hospitalVisualisation;

	// Texts for the four service points
	private Label[] servicePointStatus = new Label[4];

	// Texts for the waiting areas
	private Label emergencyWaitingStatus;
	private Label nonEmergencyWaitingStatus;

	// Texts for the statistics
	private Label totalArrivalsLabel;
	private Label emergencyPatientsLabel;
	private Label nonEmergencyPatientsLabel;
	private Label completedPatientsLabel;
	private Label emergencyCompletedPatientsLabel;
	private Label nonEmergencyCompletedPatientsLabel;
	private Label patientsStillInHospitalLabel;
	private Label averageTimeLabel;

	// Runs before the window opens and creates the controller
	@Override
	public void init() {

		Trace.setTraceLevel(Level.INFO);

		controller = new Controller(this);
	}

	// Builds the window and shows it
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

					controller.startSimulation();

					startButton.setDisable(true);
				}
			});

			slowButton = new Button("Slow down");

			slowButton.setOnAction(e -> controller.decreaseSpeed());

			speedUpButton = new Button("Speed up");

			speedUpButton.setOnAction(e -> controller.increaseSpeed());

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

			grid.setAlignment(Pos.CENTER);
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
			grid.add(resultLabel, 0, 4);
			grid.add(results, 1, 4);

			// Add the buttons
			grid.add(startButton, 0, 5);
			grid.add(speedUpButton, 0, 6);
			grid.add(slowButton, 1, 6);
			grid.add(savedRunsButton, 0, 7);

			errorLabel = new Label();
			errorLabel.setTextFill(javafx.scene.paint.Color.RED);
			errorLabel.setWrapText(true);
			errorLabel.setMaxWidth(320);
			grid.add(errorLabel, 0, 8, 2, 1);

			// The hospital drawing

			hospitalVisualisation = new HospitalVisualisation(540, 400);
			display = hospitalVisualisation;

			// Panel on the right side

			VBox hospitalPanel = new VBox(15);

			hospitalPanel.setPadding(new Insets(15));
			hospitalPanel.setAlignment(Pos.TOP_LEFT);
			hospitalPanel.setPrefWidth(320);

			// Title of the panel
			Label hospitalTitle = new Label("Hospital Status");

			hospitalTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 20)
			);

			// Names of the four service points
			String[] servicePointNames = {
					"1. Registration",
					"2. Triage",
					"3. Emergency Treatment",
					"4. Non-emergency Treatment"
			};

			// Box for the four service points
			VBox servicePointsPanel = new VBox(10);

			// Make a box for each service point
			for (int i = 0; i < 4; i++) {

				Label title = new Label(servicePointNames[i]);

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

				servicePointBox.setStyle(
						"-fx-border-color: gray; " +
								"-fx-border-radius: 5;"
				);

				servicePointsPanel.getChildren().add(servicePointBox);
			}

			// Waiting areas

			Label waitingTitle = new Label("Waiting Areas");

			waitingTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 16)
			);

			emergencyWaitingStatus = new Label(
					"Emergency Waiting Area: 0"
			);

			nonEmergencyWaitingStatus = new Label(
					"Non-emergency Waiting Area: 0"
			);

			// Put the waiting area texts under each other
			VBox waitingPanel = new VBox(
					8,
					waitingTitle,
					emergencyWaitingStatus,
					nonEmergencyWaitingStatus
			);

			// Statistics

			Label statisticsTitle = new Label("Hospital Statistics");

			statisticsTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 16)
			);

			// Statistic texts
			totalArrivalsLabel = new Label("Total Arrivals: 0");

			emergencyPatientsLabel = new Label(
					"Emergency Patients: 0"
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
					8,
					statisticsTitle,
					totalArrivalsLabel,
					emergencyPatientsLabel,
					nonEmergencyPatientsLabel,
					completedPatientsLabel,
					emergencyCompletedPatientsLabel,
					nonEmergencyCompletedPatientsLabel,
					patientsStillInHospitalLabel,
					averageTimeLabel
			);

			statisticsPanel.setPadding(new Insets(10));

			statisticsPanel.setStyle(
					"-fx-border-color: gray; " +
							"-fx-border-radius: 5;"
			);

			// Put the right side panels together

			hospitalPanel.getChildren().addAll(
					hospitalTitle,
					servicePointsPanel,
					waitingPanel,
					statisticsPanel
			);

			// Main layout: left, middle and right

			HBox hBox = new HBox();

			hBox.setPadding(new Insets(15, 12, 15, 12));
			hBox.setSpacing(15);
			hBox.setAlignment(Pos.TOP_LEFT);

			// Add the three parts to the window
			hBox.getChildren().addAll(
					grid,
					(Canvas) display,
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


	// Checks that all the boxes have sensible numbers.
	// If something is wrong we show a red message and do not start.
	private boolean inputsAreValid() {

		try {
			double simTime = Double.parseDouble(time.getText());
			long delayTime = Long.parseLong(delay.getText());
			double interval = Double.parseDouble(arrivalInterval.getText());
			double emergency = Double.parseDouble(emergencyPercentage.getText());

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

	// Returns the simulation time entered by the user
	@Override
	public double getTime() {

		return Double.parseDouble(time.getText());
	}

	// Returns the delay entered by the user
	@Override
	public long getDelay() {

		return Long.parseLong(delay.getText());
	}

	// Returns the average time between arrivals entered by the user
	@Override
	public double getArrivalInterval() {

		return Double.parseDouble(arrivalInterval.getText());
	}

	// Returns the emergency % typed by the user
	@Override
	public double getEmergencyPercentage() {

		return Double.parseDouble(emergencyPercentage.getText());
	}

	// Shows the end time
	@Override
	public void setEndingTime(double time) {

		DecimalFormat formatter = new DecimalFormat("#0.00");

		this.results.setText(formatter.format(time));

		// Simulation has ended, a new one can be started
		startButton.setDisable(false);
	}

	// Returns the drawing
	@Override
	public IVisualisation getVisualisation() {

		return display;
	}


	// Updates everything on the right side and the drawing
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

		// Update the four service points
		for (int i = 0; i < 4; i++) {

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

		// Update the emergency waiting area
		emergencyWaitingStatus.setText(
				"Emergency Waiting Area: " + waitingCounts[2]
		);

		// Update the non-emergency waiting area
		nonEmergencyWaitingStatus.setText(
				"Non-emergency Waiting Area: " + waitingCounts[3]
		);

		// Update the statistics

		// Update the total number of patient arrivals
		totalArrivalsLabel.setText(
				"Total Arrivals: " + status.getTotalArrivals()
		);

		// Update the number of emergency patients
		emergencyPatientsLabel.setText(
				"Emergency Patients: " + status.getEmergencyPatients()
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


	// Opens a new window with a table of all saved runs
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

	// Makes one column for the table
	private TableColumn<SimulationRun, Object> createColumn(String title, String field) {

		TableColumn<SimulationRun, Object> column = new TableColumn<>(title);

		column.setCellValueFactory(new PropertyValueFactory<>(field));

		return column;
	}


	public static void main(String[] args) {

		launch(args);
	}
}