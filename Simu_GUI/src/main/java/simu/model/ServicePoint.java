package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.Clock;
import simu.framework.Event;
import simu.framework.EventList;

import java.util.LinkedList;

/**
 * One service point in the hospital, for example Registration or Triage.
 * It has a queue of patients, serves one patient at a time and collects the
 * numbers that are needed for the results (busy time, served patients and
 * time spent here).
 */
public class ServicePoint {

	/** Queue of patients, first come first served */
	private LinkedList<Customer> jono = new LinkedList<>();

	/** Gives random service times */
	private ContinuousGenerator generator;

	/** The list of future events */
	private EventList eventList;

	/** The event that happens when a service ends */
	private EventType eventTypeScheduled;

	/** True when this point is serving a patient */
	private boolean reserved = false;

	/** How long this point has been serving patients */
	private double busyTime = 0;

	/** How many patients have finished here */
	private int servedCount = 0;

	/** Waiting + service time of all finished patients added together */
	private double totalTimeHere = 0;

	/** When the current service started */
	private double serviceStartTime = 0;

	/**
	 * Creates a service point.
	 *
	 * @param generator gives the random service times
	 * @param eventList the list where the 'service ends' events are added
	 * @param eventType the event that happens when a service ends here
	 */
	public ServicePoint(
			ContinuousGenerator generator,
			EventList eventList,
			EventType eventType) {

		this.eventList = eventList;
		this.generator = generator;
		this.eventTypeScheduled = eventType;
	}

	/**
	 * Adds a patient to the end of the queue.
	 *
	 * @param patient the patient who comes to this service point
	 */
	public void addQueue(Customer patient) {

		// remember when the patient came here
		patient.setServicePointArrivalTime(Clock.getInstance().getTime());

		jono.add(patient);
	}

	/**
	 * Removes the patient whose service has been completed
	 * and updates the numbers of this service point.
	 *
	 * @return the patient who was served
	 */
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

	/**
	 * Starts serving the first patient in the queue.
	 * Draws a random service time and adds the 'service ends' event to the event list.
	 */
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

	/**
	 * Tells if this point is serving someone right now.
	 *
	 * @return true if a patient is being served
	 */
	public boolean isReserved() {
		return reserved;
	}

	/**
	 * Tells if anyone is in the queue.
	 *
	 * @return true if the queue is not empty
	 */
	public boolean isOnQueue() {
		return !jono.isEmpty();
	}

	/**
	 * Returns the total number of patients in the queue
	 * (also the one being served).
	 *
	 * @return number of patients at this service point
	 */
	public int getQueueSize() {
		return jono.size();
	}

	/**
	 * Returns the number of patients waiting for service
	 * (not the one being served).
	 *
	 * @return number of waiting patients
	 */
	public int getWaitingCount() {

		if (reserved) {
			return jono.size() - 1;
		}

		return jono.size();
	}

	/**
	 * How many patients have finished at this service point.
	 *
	 * @return number of served patients
	 */
	public int getServedCount() {
		return servedCount;
	}

	/**
	 * How busy this point was in percent (busy time / total time).
	 *
	 * @param totalTime the simulation time so far
	 * @return busy percentage, 0 if the time is 0
	 */
	public double getUtilization(double totalTime) {
		if (totalTime <= 0) {
			return 0;
		}
		return busyTime / totalTime * 100;
	}

	/**
	 * Average service time of one patient (busy time / served patients).
	 *
	 * @return average service time, 0 if nobody has been served yet
	 */
	public double getAverageServiceTime() {
		if (servedCount == 0) {
			return 0;
		}
		return busyTime / servedCount;
	}

	/**
	 * Average time a patient spends at this point, waiting + service
	 * (total time here / served patients).
	 *
	 * @return average time at this point, 0 if nobody has been served yet
	 */
	public double getAverageTimeHere() {
		if (servedCount == 0) {
			return 0;
		}
		return totalTimeHere / servedCount;
	}

	/**
	 * Returns the patient currently receiving service.
	 *
	 * @return the patient being served, or null if the point is free
	 */
	public Customer getCurrentCustomer() {

		if (reserved) {
			return jono.peek();
		}

		return null;
	}
}
