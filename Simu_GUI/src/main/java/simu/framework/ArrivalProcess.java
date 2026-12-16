package simu.framework;
import eduni.distributions.*;
import simu.model.EventType;

/**
 * Makes the arrival events of new patients.
 * The time between two arrivals comes from a random number generator.
 */
public class ArrivalProcess {

	/** Gives the random time between two arrivals */
	private ContinuousGenerator generator;

	/** The list where the arrival events are added */
	private EventList eventList;

	/** The type of the arrival event (ARR1) */
	private EventType type;

	/**
	 * Creates the arrival process.
	 *
	 * @param g gives the random time between arrivals
	 * @param tl the event list where the arrivals are added
	 * @param type the type of the arrival event
	 */
	public ArrivalProcess(ContinuousGenerator g, EventList tl, EventType type) {
		this.generator = g;
		this.eventList = tl;
		this.type = type;
	}

	/**
	 * Adds the next arrival to the event list.
	 * The arrival time is the current time plus a random time.
	 */
	public void generateNext() {
		Event t = new Event(type, Clock.getInstance().getTime() + generator.sample());
		eventList.add(t);
	}

}
