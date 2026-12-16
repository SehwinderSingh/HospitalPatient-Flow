package simu.model;

/**
 * Holds the current numbers of the hospital so the window can show them.
 * MyEngine makes a new HospitalStatus after every step and sends it to the
 * controller. The arrays have one value for each of the five service points
 * (0 Registration, 1 Triage, 2 Emergency, 3 Non-emergency, 4 Lab).
 */
public class HospitalStatus {

    /** Stores the total number of patients in each service point queue */
    private final int[] queueSizes;

    /** Stores the number of patients waiting at each service point */
    private final int[] waitingCounts;

    /** Numbers of the patients being served right now (0 = nobody) */
    private final int[] currentPatientIds;

    /** Stores the total number of patients who have arrived */
    private final int totalArrivals;

    /** Stores the total number of emergency patients */
    private final int emergencyPatients;

    /** Stores the total number of non-emergency patients */
    private final int nonEmergencyPatients;

    /** Stores the total number of patients who completed treatment */
    private final int completedPatients;

    /** Stores the number of emergency patients who completed treatment */
    private final int emergencyCompletedPatients;

    /** Stores the number of non-emergency patients who completed treatment */
    private final int nonEmergencyCompletedPatients;

    /** Stores the average time patients spent in the hospital */
    private final double averageTimeInHospital;

    /** Busy time of each service point in percent */
    private final double[] utilizations;

    /** Average service time of each service point */
    private final double[] averageServiceTimes;

    /** Average waiting + service time of each service point */
    private final double[] averageTimesHere;

    /** How many patients came by ambulance and went directly to emergency */
    private final int directPatients;

    /**
     * Creates the object with the latest numbers.
     *
     * @param queueSizes patients at each service point
     * @param waitingCounts waiting patients at each service point
     * @param currentPatientIds number of the patient being served at each point (0 = nobody)
     * @param totalArrivals all patients who have arrived
     * @param emergencyPatients emergency patients who have arrived
     * @param nonEmergencyPatients non-emergency patients who have arrived
     * @param completedPatients patients who have left the hospital
     * @param emergencyCompletedPatients emergency patients who have left
     * @param nonEmergencyCompletedPatients non-emergency patients who have left
     * @param averageTimeInHospital average time from arrival to leaving
     * @param utilizations busy percent of each service point
     * @param averageServiceTimes average service time of each service point
     * @param averageTimesHere average waiting + service time of each service point
     * @param directPatients patients who came by ambulance
     */
    public HospitalStatus(
            int[] queueSizes,
            int[] waitingCounts,
            int[] currentPatientIds,
            int totalArrivals,
            int emergencyPatients,
            int nonEmergencyPatients,
            int completedPatients,
            int emergencyCompletedPatients,
            int nonEmergencyCompletedPatients,
            double averageTimeInHospital,
            double[] utilizations,
            double[] averageServiceTimes,
            double[] averageTimesHere,
            int directPatients) {

        // Make copies of the arrays so they can't be changed from outside
        this.queueSizes = queueSizes.clone();
        this.waitingCounts = waitingCounts.clone();
        this.currentPatientIds = currentPatientIds.clone();

        // Save the hospital numbers
        this.totalArrivals = totalArrivals;
        this.emergencyPatients = emergencyPatients;
        this.nonEmergencyPatients = nonEmergencyPatients;
        this.completedPatients = completedPatients;

        // Save how many patients finished each treatment
        this.emergencyCompletedPatients = emergencyCompletedPatients;
        this.nonEmergencyCompletedPatients = nonEmergencyCompletedPatients;

        // Save the average time in hospital
        this.averageTimeInHospital = averageTimeInHospital;

        // Store the results of each service point
        this.utilizations = utilizations.clone();
        this.averageServiceTimes = averageServiceTimes.clone();
        this.averageTimesHere = averageTimesHere.clone();

        this.directPatients = directPatients;
    }

    /**
     * Returns the busy percent of each service point.
     *
     * @return copy of the busy percentages
     */
    public double[] getUtilizations() {
        return utilizations.clone();
    }

    /**
     * Returns the average service time of each service point.
     *
     * @return copy of the average service times
     */
    public double[] getAverageServiceTimes() {
        return averageServiceTimes.clone();
    }

    /**
     * Returns how many patients came by ambulance.
     *
     * @return number of ambulance patients
     */
    public int getDirectPatients() {
        return directPatients;
    }

    /**
     * Returns the average waiting + service time of each service point.
     *
     * @return copy of the average times
     */
    public double[] getAverageTimesHere() {
        return averageTimesHere.clone();
    }

    /**
     * Returns the queue sizes of all service points.
     *
     * @return copy of the queue sizes
     */
    public int[] getQueueSizes() {
        return queueSizes.clone();
    }

    /**
     * Returns the waiting counts of all service points.
     *
     * @return copy of the waiting counts
     */
    public int[] getWaitingCounts() {
        return waitingCounts.clone();
    }

    /**
     * Returns the IDs of patients currently being served.
     *
     * @return copy of the patient IDs (0 = nobody)
     */
    public int[] getCurrentPatientIds() {
        return currentPatientIds.clone();
    }

    /**
     * Returns the total number of patient arrivals.
     *
     * @return number of arrivals
     */
    public int getTotalArrivals() {
        return totalArrivals;
    }

    /**
     * Returns the total number of emergency patients.
     *
     * @return number of emergency patients
     */
    public int getEmergencyPatients() {
        return emergencyPatients;
    }

    /**
     * Returns the total number of non-emergency patients.
     *
     * @return number of non-emergency patients
     */
    public int getNonEmergencyPatients() {
        return nonEmergencyPatients;
    }

    /**
     * Returns the total number of completed patients.
     *
     * @return number of patients who have left
     */
    public int getCompletedPatients() {
        return completedPatients;
    }

    /**
     * Returns the number of completed emergency patients.
     *
     * @return number of emergency patients who have left
     */
    public int getEmergencyCompletedPatients() {
        return emergencyCompletedPatients;
    }

    /**
     * Returns the number of completed non-emergency patients.
     *
     * @return number of non-emergency patients who have left
     */
    public int getNonEmergencyCompletedPatients() {
        return nonEmergencyCompletedPatients;
    }

    /**
     * Returns the average time patients spent in the hospital.
     *
     * @return average time from arrival to leaving
     */
    public double getAverageTimeInHospital() {
        return averageTimeInHospital;
    }

    /**
     * Calculates the number of patients still in the hospital.
     *
     * @return arrivals minus completed patients
     */
    public int getPatientsStillInHospital() {
        return totalArrivals - completedPatients;
    }
}
