package simu.framework;

import java.util.PriorityQueue;

/**
 * The list of future events. The event with the earliest time is always first.
 */
public class EventList {

	/** The events, sorted by time */
	private PriorityQueue<Event> lista = new PriorityQueue<Event>();

	/**
	 * Creates an empty event list.
	 */
	public EventList() {
	}

	/**
	 * Takes the first (earliest) event out of the list.
	 *
	 * @return the earliest event
	 */
	public Event remove(){
		return lista.remove();
	}

	/**
	 * Adds an event to the list.
	 *
	 * @param t the event to add
	 */
	public void add(Event t){
		lista.add(t);
	}

	/**
	 * Returns the time of the next event without removing it.
	 *
	 * @return time of the earliest event
	 */
	public double getNextTime(){
		return lista.peek().getTime();
	}


}
