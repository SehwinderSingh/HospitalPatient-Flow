package simu.framework;

/**
 * Something that happens at a certain time, for example a patient arriving
 * or a service ending. Events are sorted by their time in the event list.
 */
public class Event implements Comparable<Event> {

	/** What kind of event this is */
	private IEventType type;

	/** When the event happens */
	private double time;

	/**
	 * Creates an event.
	 *
	 * @param type what kind of event it is
	 * @param time when the event happens
	 */
	public Event(IEventType type, double time) {
		this.type = type;
		this.time = time;
	}

	/**
	 * Changes the type of the event.
	 *
	 * @param type the new type
	 */
	public void setType(IEventType type) {
		this.type = type;
	}

	/**
	 * Returns the type of the event.
	 *
	 * @return the event type
	 */
	public IEventType getType() {
		return type;
	}

	/**
	 * Changes the time of the event.
	 *
	 * @param time the new time
	 */
	public void setTime(double time) {
		this.time = time;
	}

	/**
	 * Returns the time of the event.
	 *
	 * @return the event time
	 */
	public double getTime() {
		return time;
	}

	/**
	 * Compares two events by their time, so the earlier event comes first.
	 *
	 * @param arg the other event
	 * @return -1 if this event is earlier, 1 if it is later, 0 if they are at the same time
	 */
	@Override
	public int compareTo(Event arg) {
		if (this.time < arg.time) return -1;
		else if (this.time > arg.time) return 1;
		return 0;
	}
}
