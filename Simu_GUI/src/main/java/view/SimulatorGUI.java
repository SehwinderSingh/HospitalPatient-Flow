
package view;

import java.text.DecimalFormat;

import controller.*;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import simu.framework.Trace;
import simu.framework.Trace.Level;
import simu.model.HospitalStatus;

// Main GUI for the hospital patient flow simulation
public class SimulatorGUI extends Application implements ISimulatorUI {

	// Controller object used by the View to communicate with the Model
	private IControllerVtoM controller;

	// Simulation input fields and result labels
	private TextField time;
	private TextField delay;
	private Label results;

	private Label timeLabel;
	private Label delayLabel;
	private Label resultLabel;

	// Simulation control buttons
	private Button startButton;
	private Button slowButton;
	private Button speedUpButton;

	// Original visualisation area
	private IVisualisation display;

	// Drawing of the hospital (the same object as display)
	private HospitalVisualisation hospitalVisualisation;

	// Hospital service point labels
	private Label[] servicePointStatus = new Label[4];

	// Waiting area labels
	private Label emergencyWaitingStatus;
	private Label nonEmergencyWaitingStatus;

	// Hospital statistics labels
	private Label totalArrivalsLabel;
	private Label emergencyPatientsLabel;
	private Label nonEmergencyPatientsLabel;
	private Label completedPatientsLabel;
	private Label emergencyCompletedPatientsLabel;
	private Label nonEmergencyCompletedPatientsLabel;
	private Label patientsStillInHospitalLabel;
	private Label averageTimeLabel;

	// Initializes the application and creates the Controller
	@Override
	public void init() {

		Trace.setTraceLevel(Level.INFO);

		controller = new Controller(this);
	}

	// Creates and displays the main application window
	@Override
	public void start(Stage primaryStage) {

		try {

			// Defines what happens when the window is closed
			primaryStage.setOnCloseRequest(t -> {
				Platform.exit();
				System.exit(0);
			});

			primaryStage.setTitle("Hospital Patient Flow Simulation");

			// ----------------------------------------
			// 1. Create simulation control buttons
			// ----------------------------------------

			startButton = new Button("Start simulation");

			startButton.setOnAction(event -> {

				controller.startSimulation();

				startButton.setDisable(true);
			});

			slowButton = new Button("Slow down");

			slowButton.setOnAction(e -> controller.decreaseSpeed());

			speedUpButton = new Button("Speed up");

			speedUpButton.setOnAction(e -> controller.increaseSpeed());

			// ----------------------------------------
			// 2. Create simulation input fields
			// ----------------------------------------

			timeLabel = new Label("Simulation time:");

			timeLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			time = new TextField("Give time");

			time.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			time.setPrefWidth(150);

			delayLabel = new Label("Delay:");

			delayLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			delay = new TextField("Give delay");

			delay.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			delay.setPrefWidth(150);

			// ----------------------------------------
			// 3. Create simulation result display
			// ----------------------------------------

			resultLabel = new Label("Total time:");

			resultLabel.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			results = new Label();

			results.setFont(
					Font.font("Tahoma", FontWeight.NORMAL, 20)
			);

			results.setPrefWidth(150);

			// ----------------------------------------
			// 4. Arrange simulation controls in GridPane
			// ----------------------------------------

			GridPane grid = new GridPane();

			grid.setAlignment(Pos.CENTER);
			grid.setVgap(10);
			grid.setHgap(5);

			// Add input fields and labels
			grid.add(timeLabel, 0, 0);
			grid.add(time, 1, 0);

			grid.add(delayLabel, 0, 1);
			grid.add(delay, 1, 1);

			// Add simulation result
			grid.add(resultLabel, 0, 2);
			grid.add(results, 1, 2);

			// Add control buttons
			grid.add(startButton, 0, 3);
			grid.add(speedUpButton, 0, 4);
			grid.add(slowButton, 1, 4);

			// ----------------------------------------
			// 5. Create the hospital visualisation area
			// ----------------------------------------

			hospitalVisualisation = new HospitalVisualisation(540, 400);
			display = hospitalVisualisation;

			// ----------------------------------------
			// 6. Create the hospital status panel
			// ----------------------------------------

			VBox hospitalPanel = new VBox(15);

			hospitalPanel.setPadding(new Insets(15));
			hospitalPanel.setAlignment(Pos.TOP_LEFT);
			hospitalPanel.setPrefWidth(320);

			// Hospital panel title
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

			// Container for all four service points
			VBox servicePointsPanel = new VBox(10);

			// Create a separate display box for each service point
			for (int i = 0; i < 4; i++) {

				Label title = new Label(servicePointNames[i]);

				title.setFont(
						Font.font("Tahoma", FontWeight.BOLD, 14)
				);

				// Initial service point status
				servicePointStatus[i] = new Label(
						"In queue: 0 | Waiting: 0 | Serving: None"
				);

				// Allow status text to wrap onto multiple lines
				servicePointStatus[i].setWrapText(true);

				servicePointStatus[i].setMinWidth(260);
				servicePointStatus[i].setPrefWidth(280);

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

			// ----------------------------------------
			// 7. Create the two waiting areas
			// ----------------------------------------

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

			// Arrange the waiting area labels vertically
			VBox waitingPanel = new VBox(
					8,
					waitingTitle,
					emergencyWaitingStatus,
					nonEmergencyWaitingStatus
			);

			// ----------------------------------------
			// 8. Create the hospital statistics panel
			// ----------------------------------------

			Label statisticsTitle = new Label("Hospital Statistics");

			statisticsTitle.setFont(
					Font.font("Tahoma", FontWeight.BOLD, 16)
			);

			// Create labels for hospital statistics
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

			// Create labels for completed emergency and non-emergency patients
			emergencyCompletedPatientsLabel = new Label(
					"Emergency Completed Patients: 0"
			);

			nonEmergencyCompletedPatientsLabel = new Label(
					"Non-emergency Completed Patients: 0"
			);

			// Display the number of patients still in the hospital
			patientsStillInHospitalLabel = new Label(
					"Patients Still in Hospital: 0"
			);

			averageTimeLabel = new Label(
					"Average Time in Hospital: 0.00"
			);

			// Arrange statistics vertically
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

			// ----------------------------------------
			// 9. Add all hospital panels together
			// ----------------------------------------

			hospitalPanel.getChildren().addAll(
					hospitalTitle,
					servicePointsPanel,
					waitingPanel,
					statisticsPanel
			);

			// ----------------------------------------
			// 10. Create the main horizontal layout
			// ----------------------------------------

			HBox hBox = new HBox();

			hBox.setPadding(new Insets(15, 12, 15, 12));
			hBox.setSpacing(15);
			hBox.setAlignment(Pos.TOP_LEFT);

			// Add simulation controls, hospital visualisation,
			// and hospital status panel to the main window
			hBox.getChildren().addAll(
					grid,
					(Canvas) display,
					hospitalPanel
			);

			// ----------------------------------------
			// 11. Create and display the application window
			// ----------------------------------------

			Scene scene = new Scene(hBox);

			primaryStage.setScene(scene);
			primaryStage.setTitle("Hospital Patient Flow Simulation");

			primaryStage.show();

		} catch (Exception e) {

			e.printStackTrace();
		}
	}

	// ----------------------------------------
	// ISimulatorUI interface methods
	// ----------------------------------------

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

	// Displays the final simulation time
	@Override
	public void setEndingTime(double time) {

		DecimalFormat formatter = new DecimalFormat("#0.00");

		this.results.setText(formatter.format(time));

		// Simulation has ended, a new one can be started
		startButton.setDisable(false);
	}

	// Returns the visualisation component
	@Override
	public IVisualisation getVisualisation() {

		return display;
	}

	// ----------------------------------------
	// Hospital status update method
	// ----------------------------------------

	// Updates the hospital status displayed in the GUI
	@Override
	public void updateHospitalDisplay(HospitalStatus status) {

		// Get the latest queue information from the Model
		int[] queueSizes = status.getQueueSizes();

		int[] waitingCounts = status.getWaitingCounts();

		int[] currentPatientIds = status.getCurrentPatientIds();

		// Update the hospital drawing
		hospitalVisualisation.drawHospital(status);

		// Update the four service points
		for (int i = 0; i < 4; i++) {

			// Check whether a patient is currently being served
			String servingPatient;

			if (currentPatientIds[i] == 0) {

				servingPatient = "None";

			} else {

				servingPatient = "Patient #" + currentPatientIds[i];
			}

			// Display queue size, waiting count and current patient
			servicePointStatus[i].setText(
					"In queue: " + queueSizes[i]
							+ " | Waiting: " + waitingCounts[i]
							+ " | Serving: " + servingPatient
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

		// ----------------------------------------
		// Update hospital statistics
		// ----------------------------------------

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

	// ----------------------------------------
	// JavaFX application entry point
	// ----------------------------------------

	public static void main(String[] args) {

		launch(args);
	}
}