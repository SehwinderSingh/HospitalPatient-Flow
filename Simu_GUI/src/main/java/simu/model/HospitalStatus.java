
package simu.model;

public class HospitalStatus {

    // Stores the total number of patients at each service point
    private final int[] queueSizes;

    // Stores the number of patients waiting at each service point
    private final int[] waitingCounts;

    // Stores the ID of the patient currently being served
    // Zero means that no patient is being served
    private final int[] currentPatientIds;

    public HospitalStatus(
            int[] queueSizes,
            int[] waitingCounts,
            int[] currentPatientIds) {

        this.queueSizes = queueSizes.clone();
        this.waitingCounts = waitingCounts.clone();
        this.currentPatientIds = currentPatientIds.clone();
    }

    public int[] getQueueSizes() {
        return queueSizes.clone();
    }

    public int[] getWaitingCounts() {
        return waitingCounts.clone();
    }

    public int[] getCurrentPatientIds() {
        return currentPatientIds.clone();
    }
}
