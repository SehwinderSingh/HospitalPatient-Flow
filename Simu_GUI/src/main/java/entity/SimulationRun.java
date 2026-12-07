package entity;

// One saved simulation run: what the user typed in and what came out
public class SimulationRun {

	private int id;

	// What the user typed in
	private double simulationTime;
	private double arrivalInterval;
	private double emergencyPercentage;

	// What came out
	private int totalArrivals;
	private int emergencyPatients;
	private int nonEmergencyPatients;
	private int completedPatients;
	private int patientsStillInHospital;
	private double averageTimeInHospital;

	// How busy each service point was (in percent)
	private double registrationUtilization;
	private double triageUtilization;
	private double emergencyUtilization;
	private double nonEmergencyUtilization;

	public SimulationRun(int id, double simulationTime, double arrivalInterval, double emergencyPercentage,
						 int totalArrivals, int emergencyPatients, int nonEmergencyPatients,
						 int completedPatients, int patientsStillInHospital, double averageTimeInHospital,
						 double registrationUtilization, double triageUtilization,
						 double emergencyUtilization, double nonEmergencyUtilization) {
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
	}

	public int getId() {
		return id;
	}

	public double getSimulationTime() {
		return simulationTime;
	}

	public double getArrivalInterval() {
		return arrivalInterval;
	}

	public double getEmergencyPercentage() {
		return emergencyPercentage;
	}

	public int getTotalArrivals() {
		return totalArrivals;
	}

	public int getEmergencyPatients() {
		return emergencyPatients;
	}

	public int getNonEmergencyPatients() {
		return nonEmergencyPatients;
	}

	public int getCompletedPatients() {
		return completedPatients;
	}

	public int getPatientsStillInHospital() {
		return patientsStillInHospital;
	}

	public double getAverageTimeInHospital() {
		return averageTimeInHospital;
	}

	public double getRegistrationUtilization() {
		return registrationUtilization;
	}

	public double getTriageUtilization() {
		return triageUtilization;
	}

	public double getEmergencyUtilization() {
		return emergencyUtilization;
	}

	public double getNonEmergencyUtilization() {
		return nonEmergencyUtilization;
	}
}
