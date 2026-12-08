
package simu.model;

import simu.framework.Clock;
import simu.framework.Trace;

public class Customer {

	private double arrivalTime;
	private double removalTime;
	private int id;

	// Stores whether the patient needs emergency treatment
	private boolean emergency;

	// True if the patient came by ambulance and went straight to emergency
	private boolean direct = false;

	// Time when the patient joined the queue of the service point they are in now
	private double servicePointArrivalTime;

	private static int i = 1;
	private static double sum = 0;

	// Creates a non-emergency patient by default
	public Customer() {
		this(false);
	}

	// Creates a patient, emergency or not
	public Customer(boolean emergency) {

		id = i++;

		// Save the patient's type
		this.emergency = emergency;

		// Save the arrival time
		arrivalTime = Clock.getInstance().getTime();

		Trace.out(Trace.Level.INFO,
				"New patient #" + id + " arrived at " + arrivalTime);
	}

	// Starts the patient numbering again from 1 (called when a new simulation starts)
	public static void resetCounter() {
		i = 1;
		sum = 0;
	}

	public double getServicePointArrivalTime() {
		return servicePointArrivalTime;
	}

	public void setServicePointArrivalTime(double servicePointArrivalTime) {
		this.servicePointArrivalTime = servicePointArrivalTime;
	}

	// Returns true if the patient is an emergency patient
	public boolean isEmergency() {
		return emergency;
	}

	// Returns true if the patient came by ambulance
	public boolean isDirect() {
		return direct;
	}

	public void setDirect(boolean direct) {
		this.direct = direct;
	}

	// Returns the patient's ID
	public int getId() {
		return id;
	}

	public double getRemovalTime() {
		return removalTime;
	}

	public void setRemovalTime(double removalTime) {
		this.removalTime = removalTime;
	}

	public double getArrivalTime() {
		return arrivalTime;
	}

	public void setArrivalTime(double arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	// Prints how long the patient was in the hospital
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