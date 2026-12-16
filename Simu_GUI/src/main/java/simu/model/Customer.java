package simu.model;

import simu.framework.Clock;
import simu.framework.Trace;

/**
 * One patient in the hospital simulation.
 * The patient remembers when they arrived, when they left, if they are an
 * emergency patient and if they came by ambulance.
 */
public class Customer {

	/** Time when the patient arrived at the hospital */
	private double arrivalTime;

	/** Time when the patient left the hospital */
	private double removalTime;

	/** Number of the patient (1, 2, 3 ...) */
	private int id;

	/** Stores whether the patient needs emergency treatment */
	private boolean emergency;

	/** True if the patient came by ambulance and went straight to emergency */
	private boolean direct = false;

	/** Time when the patient joined the queue of the service point they are in now */
	private double servicePointArrivalTime;

	/** Number that the next new patient will get */
	private static int i = 1;

	/** Total time in the hospital of all finished patients added together */
	private static double sum = 0;

	/**
	 * Creates a non-emergency patient by default.
	 */
	public Customer() {
		this(false);
	}

	/**
	 * Creates a patient, emergency or not.
	 * The patient gets the next number and the current time as the arrival time.
	 *
	 * @param emergency true if the patient needs emergency treatment
	 */
	public Customer(boolean emergency) {

		id = i++;

		// Save the patient's type
		this.emergency = emergency;

		// Save the arrival time
		arrivalTime = Clock.getInstance().getTime();

		Trace.out(Trace.Level.INFO,
				"New patient #" + id + " arrived at " + arrivalTime);
	}

	/**
	 * Starts the patient numbering again from 1 (called when a new simulation starts).
	 */
	public static void resetCounter() {
		i = 1;
		sum = 0;
	}

	/**
	 * Returns the time when the patient joined the queue they are in now.
	 *
	 * @return time of joining the current queue
	 */
	public double getServicePointArrivalTime() {
		return servicePointArrivalTime;
	}

	/**
	 * Saves the time when the patient joined a queue.
	 *
	 * @param servicePointArrivalTime time of joining the queue
	 */
	public void setServicePointArrivalTime(double servicePointArrivalTime) {
		this.servicePointArrivalTime = servicePointArrivalTime;
	}

	/**
	 * Tells if the patient is an emergency patient.
	 *
	 * @return true if the patient is an emergency patient
	 */
	public boolean isEmergency() {
		return emergency;
	}

	/**
	 * Tells if the patient came by ambulance.
	 *
	 * @return true if the patient came by ambulance
	 */
	public boolean isDirect() {
		return direct;
	}

	/**
	 * Marks if the patient came by ambulance.
	 *
	 * @param direct true if the patient came by ambulance
	 */
	public void setDirect(boolean direct) {
		this.direct = direct;
	}

	/**
	 * Returns the patient's number.
	 *
	 * @return the patient's ID
	 */
	public int getId() {
		return id;
	}

	/**
	 * Returns the time when the patient left the hospital.
	 *
	 * @return the leaving time
	 */
	public double getRemovalTime() {
		return removalTime;
	}

	/**
	 * Saves the time when the patient left the hospital.
	 *
	 * @param removalTime the leaving time
	 */
	public void setRemovalTime(double removalTime) {
		this.removalTime = removalTime;
	}

	/**
	 * Returns the time when the patient arrived at the hospital.
	 *
	 * @return the arrival time
	 */
	public double getArrivalTime() {
		return arrivalTime;
	}

	/**
	 * Changes the arrival time of the patient.
	 *
	 * @param arrivalTime the new arrival time
	 */
	public void setArrivalTime(double arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	/**
	 * Prints how long the patient was in the hospital
	 * and the current average time of all finished patients.
	 */
	public void reportResults() {

		Trace.out(Trace.Level.INFO, "\nPatient " + id + " ready!");
		Trace.out(Trace.Level.INFO, "Patient " + id + " arrived: " + arrivalTime);
		Trace.out(Trace.Level.INFO, "Patient " + id + " removed: " + removalTime);
		Trace.out(Trace.Level.INFO, "Patient " + id + " stayed: "
				+ (removalTime - arrivalTime));

		sum += (removalTime - arrivalTime);

		double mean = sum / id;

		System.out.println("Current mean of patient time in the hospital: " + mean);
	}
}
