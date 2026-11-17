package simu.model;
import simu.framework.*;

 // Patient in the hospital simulation.
public class Customer {
	private double arrivalTime;
	private double removalTime;
	private int id;
	private boolean emergency;		// decided in triage
	private static int i = 1;
	private static long sum = 0;

	//Create a unique patient

	public Customer() {
	    id = i++;

		arrivalTime = Clock.getInstance().getClock();
		Trace.out(Trace.Level.INFO, "New patient #" + id + " arrived at  " + arrivalTime);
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

	public int getId() {
		return id;
	}

	public boolean isEmergency() {
		return emergency;
	}

	public void setEmergency(boolean emergency) {
		this.emergency = emergency;
	}

	//Report the measured variables of the patient. In this case to the diagnostic output.
	public void reportResults() {
		Trace.out(Trace.Level.INFO, "\nPatient " + id + " ready! ");
		Trace.out(Trace.Level.INFO, "Patient "   + id + " route: " + (emergency ? "emergency" : "non-emergency"));
		Trace.out(Trace.Level.INFO, "Patient "   + id + " arrived: " + arrivalTime);
		Trace.out(Trace.Level.INFO, "Patient "   + id + " removed: " + removalTime);
		Trace.out(Trace.Level.INFO, "Patient "   + id + " stayed: "  + (removalTime - arrivalTime));

		sum += (removalTime - arrivalTime);
		double mean = sum/id;
		System.out.println("Current mean of the patient times in hospital " + mean);
	}
}
