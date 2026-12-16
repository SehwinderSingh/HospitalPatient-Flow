package entity;

/**
 * One saved simulation run: what the user typed in and what came out.
 * One object is one row in the simulation_run table.
 */
public class SimulationRun {

	/** Number of the run in the database */
	private int id;

	/** Simulation time the user typed */
	private double simulationTime;

	/** Average time between arrivals the user typed */
	private double arrivalInterval;

	/** Emergency patients in percent, typed by the user */
	private double emergencyPercentage;

	/** All patients who arrived */
	private int totalArrivals;

	/** Emergency patients who arrived */
	private int emergencyPatients;

	/** Non-emergency patients who arrived */
	private int nonEmergencyPatients;

	/** Patients who left the hospital */
	private int completedPatients;

	/** Patients still in the hospital at the end */
	private int patientsStillInHospital;

	/** Average time from arrival to leaving */
	private double averageTimeInHospital;

	/** How busy Registration was (in percent) */
	private double registrationUtilization;

	/** How busy Triage was (in percent) */
	private double triageUtilization;

	/** How busy Emergency Treatment was (in percent) */
	private double emergencyUtilization;

	/** How busy Non-emergency Treatment was (in percent) */
	private double nonEmergencyUtilization;

	/** Ambulance % the user typed */
	private double ambulancePercentage;

	/** How many patients came by ambulance and went directly to emergency */
	private int directPatients;

	/** How busy the lab was (in percent) */
	private double labUtilization;

	/**
	 * Creates one run with all its inputs and results.
	 *
	 * @param id number of the run (0 for a new run, the database gives the real number)
	 * @param simulationTime simulation time
	 * @param arrivalInterval average time between arrivals
	 * @param emergencyPercentage emergency patients in percent
	 * @param totalArrivals all patients who arrived
	 * @param emergencyPatients emergency patients who arrived
	 * @param nonEmergencyPatients non-emergency patients who arrived
	 * @param completedPatients patients who left the hospital
	 * @param patientsStillInHospital patients still in the hospital
	 * @param averageTimeInHospital average time in the hospital
	 * @param registrationUtilization busy % of Registration
	 * @param triageUtilization busy % of Triage
	 * @param emergencyUtilization busy % of Emergency Treatment
	 * @param nonEmergencyUtilization busy % of Non-emergency Treatment
	 * @param ambulancePercentage ambulance % typed by the user
	 * @param directPatients patients who came by ambulance
	 * @param labUtilization busy % of the Lab
	 */
	public SimulationRun(int id, double simulationTime, double arrivalInterval, double emergencyPercentage,
						 int totalArrivals, int emergencyPatients, int nonEmergencyPatients,
						 int completedPatients, int patientsStillInHospital, double averageTimeInHospital,
						 double registrationUtilization, double triageUtilization,
						 double emergencyUtilization, double nonEmergencyUtilization,
						 double ambulancePercentage, int directPatients, double labUtilization) {
		this.id = id;
		this.simulationTime = simulationTime;
		this.arrivalInterval = arrivalInterval;
		this.emergencyPercentage = emergencyPercentage;
		this.totalArrivals = totalArrivals;
		this.emergencyPatients = emergencyPatients;
		this.nonEmergencyPatients = nonEmergencyPatients;
		this.completedPatients = completedPatients;
		this.patientsStillInHospital = patientsStillInHospital;
		this.averageTimeInHospital = averageTimeInHospital;
		this.registrationUtilization = registrationUtilization;
		this.triageUtilization = triageUtilization;
		this.emergencyUtilization = emergencyUtilization;
		this.nonEmergencyUtilization = nonEmergencyUtilization;
		this.ambulancePercentage = ambulancePercentage;
		this.directPatients = directPatients;
		this.labUtilization = labUtilization;
	}

	/**
	 * Returns the run number.
	 *
	 * @return the run number
	 */
	public int getId() {
		return id;
	}

	/**
	 * Returns the simulation time.
	 *
	 * @return the simulation time
	 */
	public double getSimulationTime() {
		return simulationTime;
	}

	/**
	 * Returns the arrival interval.
	 *
	 * @return the arrival interval
	 */
	public double getArrivalInterval() {
		return arrivalInterval;
	}

	/**
	 * Returns the emergency patients in percent.
	 *
	 * @return emergency patients in percent
	 */
	public double getEmergencyPercentage() {
		return emergencyPercentage;
	}

	/**
	 * Returns the number of arrivals.
	 *
	 * @return number of arrivals
	 */
	public int getTotalArrivals() {
		return totalArrivals;
	}

	/**
	 * Returns the number of emergency patients.
	 *
	 * @return number of emergency patients
	 */
	public int getEmergencyPatients() {
		return emergencyPatients;
	}

	/**
	 * Returns the number of non-emergency patients.
	 *
	 * @return number of non-emergency patients
	 */
	public int getNonEmergencyPatients() {
		return nonEmergencyPatients;
	}

	/**
	 * Returns the number of patients who left.
	 *
	 * @return number of patients who left
	 */
	public int getCompletedPatients() {
		return completedPatients;
	}

	/**
	 * Returns the number of patients still inside.
	 *
	 * @return number of patients still inside
	 */
	public int getPatientsStillInHospital() {
		return patientsStillInHospital;
	}

	/**
	 * Returns the average time in the hospital.
	 *
	 * @return average time in the hospital
	 */
	public double getAverageTimeInHospital() {
		return averageTimeInHospital;
	}

	/**
	 * Returns the busy % of Registration.
	 *
	 * @return busy % of Registration
	 */
	public double getRegistrationUtilization() {
		return registrationUtilization;
	}

	/**
	 * Returns the busy % of Triage.
	 *
	 * @return busy % of Triage
	 */
	public double getTriageUtilization() {
		return triageUtilization;
	}

	/**
	 * Returns the busy % of Emergency Treatment.
	 *
	 * @return busy % of Emergency Treatment
	 */
	public double getEmergencyUtilization() {
		return emergencyUtilization;
	}

	/**
	 * Returns the busy % of Non-emergency Treatment.
	 *
	 * @return busy % of Non-emergency Treatment
	 */
	public double getNonEmergencyUtilization() {
		return nonEmergencyUtilization;
	}

	/**
	 * Returns the ambulance % typed by the user.
	 *
	 * @return ambulance % typed by the user
	 */
	public double getAmbulancePercentage() {
		return ambulancePercentage;
	}

	/**
	 * Returns the number of ambulance patients.
	 *
	 * @return number of ambulance patients
	 */
	public int getDirectPatients() {
		return directPatients;
	}

	/**
	 * Returns the busy % of the Lab.
	 *
	 * @return busy % of the Lab
	 */
	public double getLabUtilization() {
		return labUtilization;
	}
}
