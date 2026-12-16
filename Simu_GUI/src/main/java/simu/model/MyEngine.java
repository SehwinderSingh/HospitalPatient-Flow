package simu.model;

import controller.IControllerMtoV;
import dao.SimulationRunDao;
import entity.SimulationRun;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.ArrivalProcess;
import simu.framework.Clock;
import simu.framework.Engine;
import simu.framework.Event;

/**
 * The engine of our hospital simulation.
 * It creates the five service points (Registration, Triage, Emergency
 * Treatment, Non-emergency Treatment and Lab tests), moves the patients
 * between them, counts the results and saves them to the database when the
 * simulation ends.
 */
public class MyEngine extends Engine {

	/** Creates new patients */
	private ArrivalProcess arrivalProcess;

	/** Stores the total number of patients who have arrived */
	private int totalArrivals = 0;

	/** Stores the total number of emergency patients */
	private int emergencyPatients = 0;

	/** Stores the total number of non-emergency patients */
	private int nonEmergencyPatients = 0;

	/** Stores the total number of patients who completed treatment */
	private int completedPatients = 0;

	/** Stores the number of emergency patients who completed treatment */
	private int emergencyCompletedPatients = 0;

	/** Stores the number of non-emergency patients who completed treatment */
	private int nonEmergencyCompletedPatients = 0;

	/** Stores the total time spent in the hospital by completed patients */
	private double totalTimeInHospital = 0;

	/** How long the simulation runs (typed in by the user) */
	private double simulationTime;

	/** Average time between two patients arriving (typed in by the user) */
	private double arrivalInterval;

	/** Chance that a patient is an emergency patient (0.0 - 1.0) */
	private double emergencyProbability;

	/** Chance that a patient needs lab tests after treatment */
	private static final double LAB_PROBABILITY = 0.4;

	/** Chance that an emergency patient comes by ambulance (0.0 - 1.0) */
	private double ambulanceProbability;

	/** How many patients went directly to emergency treatment */
	private int directPatients = 0;

	/**
	 * True when the user pressed Pause.
	 * volatile because the button and the simulation run in different threads.
	 */
	private volatile boolean paused = false;


	/**
	 * Creates the engine with the user's inputs and makes the five service points.
	 *
	 * @param controller the controller that gets the updates for the window
	 * @param arrivalInterval average time between two arriving patients
	 * @param emergencyProbability chance that a patient is an emergency patient (0.0 - 1.0)
	 * @param ambulanceProbability chance that an emergency patient comes by ambulance (0.0 - 1.0)
	 */
	public MyEngine(IControllerMtoV controller, double arrivalInterval, double emergencyProbability,
					double ambulanceProbability) {

		super(controller);

		this.arrivalInterval = arrivalInterval;
		this.emergencyProbability = emergencyProbability;
		this.ambulanceProbability = ambulanceProbability;

		// Every new simulation starts from time 0
		Clock.getInstance().setTime(0);

		Customer.resetCounter();

		// Create five service points for the hospital
		servicePoints = new ServicePoint[5];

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

		// Service Point 5: Lab tests (after treatment)
		servicePoints[4] = new ServicePoint(
				new Normal(8, 4),
				eventList,
				EventType.DEP5
		);

		// Create the patient arrival process
		arrivalProcess = new ArrivalProcess(
				new Negexp(arrivalInterval, 5),
				eventList,
				EventType.ARR1
		);
	}


	/**
	 * Runs once at the start: schedules the first patient arrival.
	 */
	@Override
	protected void initialization() {

		// Schedule the first patient arrival
		arrivalProcess.generateNext();
	}


	/**
	 * Handles each event when its time comes.
	 * ARR1 creates a new patient, DEP1 - DEP5 move the patient to the next
	 * service point or out of the hospital.
	 *
	 * @param t the event to handle
	 */
	@Override
	protected void runEvent(Event t) {

		Customer patient;
		boolean emergency;

		switch ((EventType) t.getType()) {

			case ARR1:

				// Randomly decide the patient's type
				// (the user decides how many are emergency patients)
				emergency = Math.random() < emergencyProbability;

				patient = new Customer(emergency);

				// Count the new patient
				totalArrivals++;

				// Count the patient's type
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

				// Some emergency patients come by ambulance
				// they skip registration and triage and go straight to emergency treatment
				if (emergency && Math.random() < ambulanceProbability) {

					patient.setDirect(true);
					directPatients++;

					System.out.println("Patient " + patient.getId()
							+ " came by AMBULANCE and goes directly to Emergency");

					servicePoints[2].addQueue(patient);

				} else {

					// Other patients first enter the registration queue
					servicePoints[0].addQueue(patient);
				}

				// Schedule the next patient arrival
				arrivalProcess.generateNext();

				// Show the new patient in the drawing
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

				// Some patients still need lab tests, the others go home
				sendToLabOrExit(patient);

				break;


			case DEP4:

				// Non-emergency treatment is completed
				patient = servicePoints[3].removeQueue();

				// Some patients still need lab tests, the others go home
				sendToLabOrExit(patient);

				break;


			case DEP5:

				// Lab tests are completed, the patient goes home
				patient = servicePoints[4].removeQueue();

				patientLeaves(patient);

				break;
		}
	}


	/**
	 * After treatment: 40 % of patients go to the lab, the others leave.
	 *
	 * @param patient the patient whose treatment is finished
	 */
	private void sendToLabOrExit(Customer patient) {

		if (Math.random() < LAB_PROBABILITY) {

			System.out.println("Patient " + patient.getId() + " goes to the Lab for tests");

			servicePoints[4].addQueue(patient);

		} else {

			patientLeaves(patient);
		}
	}


	/**
	 * The patient leaves the hospital: save the time and count the patient.
	 *
	 * @param patient the patient who leaves
	 */
	private void patientLeaves(Customer patient) {

		// Save the time the patient leaves
		patient.setRemovalTime(Clock.getInstance().getTime());

		// Print the patient's results
		patient.reportResults();

		// Count the finished patient
		completedPatients++;

		if (patient.isEmergency()) {
			emergencyCompletedPatients++;
		} else {
			nonEmergencyCompletedPatients++;
		}

		// Add the patient's total time in the hospital
		totalTimeInHospital += patient.getRemovalTime() - patient.getArrivalTime();
	}


	/**
	 * After each step, updates the window.
	 * If the simulation is paused, waits here until the user presses Resume or Stop.
	 */
	@Override
	protected void afterServicePoints() {

		updateHospitalStatus();

		// If paused, wait here until the user presses Resume or Stop
		while (paused) {
			try {
				sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}


	/**
	 * Pauses or continues the simulation.
	 *
	 * @param paused true to pause, false to continue
	 */
	@Override
	public void setPaused(boolean paused) {

		this.paused = paused;
	}


	/**
	 * Stops early: we make the current time the end time,
	 * so the loop ends and the results are still saved.
	 */
	@Override
	public void stopSimulation() {

		setSimulationTime(Clock.getInstance().getTime());

		paused = false;
	}


	/**
	 * Collects the current numbers of all service points and the hospital
	 * into a HospitalStatus object and sends it to the window.
	 */
	private void updateHospitalStatus() {

		int[] queueSizes = new int[5];
		int[] waitingCounts = new int[5];
		int[] currentPatientIds = new int[5];

		// Read the status of each service point
		for (int i = 0; i < 5; i++) {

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


		// Average time in hospital of the finished patients
		double averageTime = 0;

		if (completedPatients > 0) {
			averageTime = totalTimeInHospital / completedPatients;
		}


		// Results of each service point
		double time = Clock.getInstance().getTime();
		double[] utilizations = new double[5];
		double[] averageServiceTimes = new double[5];
		double[] averageTimesHere = new double[5];

		for (int i = 0; i < 5; i++) {
			utilizations[i] = servicePoints[i].getUtilization(time);
			averageServiceTimes[i] = servicePoints[i].getAverageServiceTime();
			averageTimesHere[i] = servicePoints[i].getAverageTimeHere();
		}


		// Put all the numbers in one object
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
				averageTime,
				utilizations,
				averageServiceTimes,
				averageTimesHere,
				directPatients
		);


		// Send it to the controller
		controller.updateHospitalDisplay(status);
	}


	/**
	 * Sets the end time of the simulation.
	 * We also keep the simulation time here, so we can save it with the results.
	 *
	 * @param time the end time of the simulation
	 */
	@Override
	public void setSimulationTime(double time) {

		super.setSimulationTime(time);

		simulationTime = time;
	}


	/**
	 * When the simulation ends: saves the inputs and results to the database
	 * and shows the end time in the window.
	 */
	@Override
	protected void results() {

		double time = Clock.getInstance().getTime();

		double averageTime = 0;

		if (completedPatients > 0) {
			averageTime = totalTimeInHospital / completedPatients;
		}

		// Save this run (the database gives the id, so we use 0 here)
		SimulationRun run = new SimulationRun(
				0,
				simulationTime,
				arrivalInterval,
				emergencyProbability * 100,
				totalArrivals,
				emergencyPatients,
				nonEmergencyPatients,
				completedPatients,
				totalArrivals - completedPatients,
				round(averageTime),
				round(servicePoints[0].getUtilization(time)),
				round(servicePoints[1].getUtilization(time)),
				round(servicePoints[2].getUtilization(time)),
				round(servicePoints[3].getUtilization(time)),
				ambulanceProbability * 100,
				directPatients,
				round(servicePoints[4].getUtilization(time))
		);

		new SimulationRunDao().persist(run);

		controller.showEndTime(time);
	}


	/**
	 * Rounds a number to 2 decimals.
	 *
	 * @param value the number to round
	 * @return the number with 2 decimals
	 */
	private double round(double value) {
		return Math.round(value * 100) / 100.0;
	}
}
