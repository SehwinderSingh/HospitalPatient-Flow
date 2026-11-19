
package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.Clock;
import simu.framework.Event;
import simu.framework.EventList;

import java.util.LinkedList;

public class ServicePoint {

	// Stores patients in FIFO order
	private LinkedList<Customer> jono = new LinkedList<>();

	// Generates service times
	private ContinuousGenerator generator;

	// Stores scheduled simulation events
	private EventList eventList;

	// Defines the event type scheduled when service is completed
	private EventType eventTypeScheduled;

	// Indicates whether this service point is serving a patient
	private boolean reserved = false;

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
		jono.add(patient);
	}

	// Removes the patient whose service has been completed
	public Customer removeQueue() {

		reserved = false;

		return jono.poll();
	}

	// Starts serving the first patient in the queue
	public void beginService() {

		reserved = true;

		// Generate a random service time
		double serviceTime = generator.sample();

		// Schedule the service completion event
		eventList.add(new Event(
				eventTypeScheduled,
				Clock.getInstance().getTime() + serviceTime
		));
	}

	// Checks whether the service point is currently busy
	public boolean isReserved() {
		return reserved;
	}

	// Checks whether the queue contains any patients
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

	// Returns the patient currently receiving service
	public Customer getCurrentCustomer() {

		if (reserved) {
			return jono.peek();
		}

		return null;
	}
}
