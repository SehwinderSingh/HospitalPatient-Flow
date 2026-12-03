
package simu.model;

import controller.IControllerMtoV;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.ArrivalProcess;
import simu.framework.Clock;
import simu.framework.Engine;
import simu.framework.Event;

// Main engine for the hospital patient flow simulation
public class MyEngine extends Engine {

	// Stores the patient arrival process
	private ArrivalProcess arrivalProcess;

	// ----------------------------------------
	// Hospital statistics
	// ----------------------------------------

	// Stores the total number of patients who have arrived
	private int totalArrivals = 0;

	// Stores the total number of emergency patients
	private int emergencyPatients = 0;

	// Stores the total number of non-emergency patients
	private int nonEmergencyPatients = 0;

	// Stores the total number of patients who completed treatment
	private int completedPatients = 0;

	// Stores the number of emergency patients who completed treatment
	private int emergencyCompletedPatients = 0;

	// Stores the number of non-emergency patients who completed treatment
	private int nonEmergencyCompletedPatients = 0;

	// Stores the total time spent in the hospital by completed patients
	private double totalTimeInHospital = 0;


	// Constructor
	public MyEngine(IControllerMtoV controller) {

		super(controller);

		// Every new simulation starts from time 0
		Clock.getInstance().setTime(0);

		Customer.resetCounter();

		// Create four service points for the hospital
		servicePoints = new ServicePoint[4];

		// Service Point 1: Registration
		servicePoints[0] = new ServicePoint(
				new Normal(10, 6),
				eventList,
				EventType.DEP1
		);

		// Service Point 2: Triage
		servicePoints[1] = new ServicePoint(
				new Normal(10, 10),
				eventList,
				EventType.DEP2
		);

		// Service Point 3: Emergency Treatment
		servicePoints[2] = new ServicePoint(
				new Normal(15, 5),
				eventList,
				EventType.DEP3
		);

		// Service Point 4: Non-emergency Treatment
		servicePoints[3] = new ServicePoint(
				new Normal(5, 3),
				eventList,
				EventType.DEP4
		);

		// Create the patient arrival process
		arrivalProcess = new ArrivalProcess(
				new Negexp(15, 5),
				eventList,
				EventType.ARR1
		);
	}


	// Initializes the simulation
	@Override
	protected void initialization() {

		// Schedule the first patient arrival
		arrivalProcess.generateNext();
	}


	// Processes simulation events
	@Override
	protected void runEvent(Event t) {

		Customer patient;
		boolean emergency;

		switch ((EventType) t.getType()) {

			case ARR1:

				// Randomly determine the patient's type
				// 20% emergency patients and 80% non-emergency patients
				emergency = Math.random() < 0.20;

				patient = new Customer(emergency);

				// Update total arrival statistics
				totalArrivals++;

				// Update patient type statistics
				if (emergency) {
					emergencyPatients++;
				} else {
					nonEmergencyPatients++;
				}

				// Print the patient's type
				System.out.println(
						"Patient " + patient.getId()
								+ (emergency
								? " is an EMERGENCY patient"
								: " is a NON-EMERGENCY patient")
				);

				// All patients first enter the registration queue
				servicePoints[0].addQueue(patient);

				// Schedule the next patient arrival
				arrivalProcess.generateNext();

				// Update the original customer visualisation
				controller.visualiseCustomer();

				break;


			case DEP1:

				// Registration is completed
				patient = servicePoints[0].removeQueue();

				// Move the patient to the triage queue
				servicePoints[1].addQueue(patient);

				break;


			case DEP2:

				// Triage is completed
				patient = servicePoints[1].removeQueue();

				if (patient.isEmergency()) {

					// Send the patient to emergency treatment
					servicePoints[2].addQueue(patient);

					System.out.println(
							"Patient " + patient.getId()
									+ " entered Emergency Treatment Queue"
					);

				} else {

					// Send the patient to non-emergency treatment
					servicePoints[3].addQueue(patient);

					System.out.println(
							"Patient " + patient.getId()
									+ " entered Non-emergency Treatment Queue"
					);
				}

				break;


			case DEP3:

				// Emergency treatment is completed
				patient = servicePoints[2].removeQueue();

				// Record the patient's departure time
				patient.setRemovalTime(
						Clock.getInstance().getTime()
				);

				// Report the patient's results
				patient.reportResults();

				// Update the total completed patient count
				completedPatients++;

				// Update the emergency completion count
				emergencyCompletedPatients++;

				// Add the patient's total time in the hospital
				totalTimeInHospital +=
						patient.getRemovalTime()
								- patient.getArrivalTime();

				break;


			case DEP4:

				// Non-emergency treatment is completed
				patient = servicePoints[3].removeQueue();

				// Record the patient's departure time
				patient.setRemovalTime(
						Clock.getInstance().getTime()
				);

				// Report the patient's results
				patient.reportResults();

				// Update the total completed patient count
				completedPatients++;

				// Update the non-emergency completion count
				nonEmergencyCompletedPatients++;

				// Add the patient's total time in the hospital
				totalTimeInHospital +=
						patient.getRemovalTime()
								- patient.getArrivalTime();

				break;
		}
	}


	// Updates the hospital display after service points have been checked
	@Override
	protected void afterServicePoints() {

		updateHospitalStatus();
	}


	// Collects the current hospital status and statistics
	private void updateHospitalStatus() {

		int[] queueSizes = new int[4];
		int[] waitingCounts = new int[4];
		int[] currentPatientIds = new int[4];

		// Read the status of each service point
		for (int i = 0; i < 4; i++) {

			// Get the total number of patients in the queue
			queueSizes[i] = servicePoints[i].getQueueSize();

			// Get the number of patients waiting for service
			waitingCounts[i] = servicePoints[i].getWaitingCount();

			// Get the patient currently receiving service
			Customer currentPatient =
					servicePoints[i].getCurrentCustomer();

			// Use 0 when no patient is currently being served
			if (currentPatient == null) {
				currentPatientIds[i] = 0;
			} else {
				currentPatientIds[i] = currentPatient.getId();
			}
		}


		// Calculate the average time of completed patients
		double averageTime = 0;

		if (completedPatients > 0) {
			averageTime = totalTimeInHospital / completedPatients;
		}


		// Create a snapshot of the hospital status and statistics
		HospitalStatus status = new HospitalStatus(
				queueSizes,
				waitingCounts,
				currentPatientIds,
				totalArrivals,
				emergencyPatients,
				nonEmergencyPatients,
				completedPatients,
				emergencyCompletedPatients,
				nonEmergencyCompletedPatients,
				averageTime
		);


		// Send the latest status to the Controller
		controller.updateHospitalDisplay(status);
	}


	// Displays the final simulation time
	@Override
	protected void results() {

		controller.showEndTime(
				Clock.getInstance().getTime()
		);
	}
}