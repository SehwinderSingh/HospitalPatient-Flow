
package simu.model;

// Holds the current numbers of the hospital so the window can show them
public class HospitalStatus {

    // Stores the total number of patients in each service point queue
    private final int[] queueSizes;

    // Stores the number of patients waiting at each service point
    private final int[] waitingCounts;

    // Numbers of the patients being served right now
    private final int[] currentPatientIds;

    // Stores the total number of patients who have arrived
    private final int totalArrivals;

    // Stores the total number of emergency patients
    private final int emergencyPatients;

    // Stores the total number of non-emergency patients
    private final int nonEmergencyPatients;

    // Stores the total number of patients who completed treatment
    private final int completedPatients;

    // Stores the number of emergency patients who completed treatment
    private final int emergencyCompletedPatients;

    // Stores the number of non-emergency patients who completed treatment
    private final int nonEmergencyCompletedPatients;

    // Stores the average time patients spent in the hospital
    private final double averageTimeInHospital;

    // Results of each service point
    private final double[] utilizations;           // busy time in percent
    private final double[] averageServiceTimes;    // average service time
    private final double[] averageTimesHere;       // average waiting + service time

    // How many patients came by ambulance and went directly to emergency
    private final int directPatients;

    // Creates the object with the latest numbers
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

    public double[] getUtilizations() {
        return utilizations.clone();
    }

    public double[] getAverageServiceTimes() {
        return averageServiceTimes.clone();
    }

    public int getDirectPatients() {
        return directPatients;
    }

    public double[] getAverageTimesHere() {
        return averageTimesHere.clone();
    }

    // Returns the queue sizes of all service points
    public int[] getQueueSizes() {
        return queueSizes.clone();
    }

    // Returns the waiting counts of all service points
    public int[] getWaitingCounts() {
        return waitingCounts.clone();
    }

    // Returns the IDs of patients currently being served
    public int[] getCurrentPatientIds() {
        return currentPatientIds.clone();
    }

    // Returns the total number of patient arrivals
    public int getTotalArrivals() {
        return totalArrivals;
    }

    // Returns the total number of emergency patients
    public int getEmergencyPatients() {
        return emergencyPatients;
    }

    // Returns the total number of non-emergency patients
    public int getNonEmergencyPatients() {
        return nonEmergencyPatients;
    }

    // Returns the total number of completed patients
    public int getCompletedPatients() {
        return completedPatients;
    }

    // Returns the number of completed emergency patients
    public int getEmergencyCompletedPatients() {
        return emergencyCompletedPatients;
    }

    // Returns the number of completed non-emergency patients
    public int getNonEmergencyCompletedPatients() {
        return nonEmergencyCompletedPatients;
    }

    // Returns the average time patients spent in the hospital
    public double getAverageTimeInHospital() {
        return averageTimeInHospital;
    }

    // Calculates the number of patients still in the hospital
    public int getPatientsStillInHospital() {
        return totalArrivals - completedPatients;
    }
}
