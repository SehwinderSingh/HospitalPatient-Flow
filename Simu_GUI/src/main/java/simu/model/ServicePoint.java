
package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.Clock;
import simu.framework.Event;
import simu.framework.EventList;

import java.util.LinkedList;

public class ServicePoint {

	// Queue of patients, first come first served
	private LinkedList<Customer> jono = new LinkedList<>();

	// Gives random service times
	private ContinuousGenerator generator;

	// The list of future events
	private EventList eventList;

	// The event that happens when a service ends
	private EventType eventTypeScheduled;

	// True when this point is serving a patient
	private boolean reserved = false;

	// Numbers we collect for the results
	private double busyTime = 0;			// how long this point has been serving patients
	private int servedCount = 0;			// how many patients have finished here
	private double totalTimeHere = 0;		// waiting + service time of all finished patients added together
	private double serviceStartTime = 0;	// when the current service started

	public ServicePoint(
			ContinuousGenerator generator,
			EventList eventList,
			EventType eventType) {

		this.eventList = eventList;
		this.generator = generator;
		this.eventTypeScheduled = eventType;
	}

	// Adds a patient to the end of the queue
	public void addQueue(Customer patient) {

		// remember when the patient came here
		patient.setServicePointArrivalTime(Clock.getInstance().getTime());

		jono.add(patient);
	}

	// Removes the patient whose service has been completed
	public Customer removeQueue() {

		reserved = false;

		Customer patient = jono.poll();

		// update the numbers for this service point
		double now = Clock.getInstance().getTime();
		busyTime += now - serviceStartTime;
		servedCount++;
		totalTimeHere += now - patient.getServicePointArrivalTime();

		return patient;
	}

	// Starts serving the first patient in the queue
	public void beginService() {

		reserved = true;

		serviceStartTime = Clock.getInstance().getTime();

		// Generate a random service time
		// (the normal distribution can sometimes give a negative number, so we try again)
		double serviceTime = generator.sample();
		while (serviceTime <= 0) {
			serviceTime = generator.sample();
		}

		// Add the 'service ends' event to the event list
		eventList.add(new Event(
				eventTypeScheduled,
				Clock.getInstance().getTime() + serviceTime
		));
	}

	// Is this point serving someone right now
	public boolean isReserved() {
		return reserved;
	}

	// Is anyone in the queue
	public boolean isOnQueue() {
		return !jono.isEmpty();
	}

	// Returns the total number of patients in the queue
	public int getQueueSize() {
		return jono.size();
	}

	// Returns the number of patients waiting for service
	public int getWaitingCount() {

		if (reserved) {
			return jono.size() - 1;
		}

		return jono.size();
	}

	// How many patients have finished at this service point
	public int getServedCount() {
		return servedCount;
	}

	// How busy this point was in percent (busy time / total time)
	public double getUtilization(double totalTime) {
		if (totalTime <= 0) {
			return 0;
		}
		return busyTime / totalTime * 100;
	}

	// Average service time of one patient (busy time / served patients)
	public double getAverageServiceTime() {
		if (servedCount == 0) {
			return 0;
		}
		return busyTime / servedCount;
	}

	// Average time a patient spends at this point, waiting + service (total time here / served patients)
	public double getAverageTimeHere() {
		if (servedCount == 0) {
			return 0;
		}
		return totalTimeHere / servedCount;
	}

	// Returns the patient currently receiving service
	public Customer getCurrentCustomer() {

		if (reserved) {
			return jono.peek();
		}

		return null;
	}
}
