package simu.framework;

import controller.IControllerMtoV;
import simu.model.ServicePoint;

/**
 * The base of the simulation engine. It runs in its own thread and uses the
 * three-phase method: move the clock to the next event (A), handle the events
 * of that moment (B) and start new services where possible (C).
 * MyEngine fills in the parts that belong to our hospital.
 */
public abstract class Engine extends Thread implements IEngine {

	/** Time when the simulation will stop */
	private double simulationTime = 0;

	/** Pause between two steps in milliseconds (speed of the animation) */
	private long delay = 0;

	/** Reference to the simulation clock */
	private Clock clock;

	/** The list of future events */
	protected EventList eventList;

	/** The service points of the model (created in MyEngine) */
	protected ServicePoint[] servicePoints;

	/** The controller that passes the results to the window */
	protected IControllerMtoV controller;

	/**
	 * Creates the engine. The service points are created in the MyEngine class.
	 *
	 * @param controller the controller that gets the updates for the window
	 */
	public Engine(IControllerMtoV controller) {

		this.controller = controller;

		clock = Clock.getInstance();

		eventList = new EventList();

		// Service points are created in the MyEngine class
	}

	/**
	 * Sets the maximum simulation time.
	 *
	 * @param time the end time of the simulation
	 */
	@Override
	public void setSimulationTime(double time) {
		simulationTime = time;
	}

	/**
	 * Sets the delay between simulation steps.
	 *
	 * @param time the delay in milliseconds
	 */
	@Override
	public void setDelay(long time) {
		this.delay = time;
	}

	/**
	 * Returns the current simulation delay.
	 *
	 * @return the delay in milliseconds
	 */
	@Override
	public long getDelay() {
		return delay;
	}

	/**
	 * The main loop of the simulation thread.
	 * Repeats the A, B and C phases until the simulation time is reached
	 * and then shows the results.
	 */
	@Override
	public void run() {

		// Initialize the simulation
		initialization();

		// Update the View after initialization
		afterServicePoints();

		// Continue simulation while the simulation time allows
		while (simulate()) {

			// Control the simulation speed
			delay();

			// Move the simulation clock to the next event
			clock.setTime(currentTime());

			// Process all events at the current simulation time
			runBEvents();

			// Start services at available service points
			tryCEvents();

			// Update the View after service points have been checked
			afterServicePoints();
		}

		// Display the final simulation results
		results();
	}

	/**
	 * B phase: handles all events that happen at the current time.
	 */
	private void runBEvents() {

		while (eventList.getNextTime() == clock.getTime()) {
			runEvent(eventList.remove());
		}
	}

	/**
	 * C phase: checks whether service points can start serving patients.
	 */
	private void tryCEvents() {

		for (ServicePoint p : servicePoints) {

			if (!p.isReserved() && p.isOnQueue()) {
				p.beginService();
			}
		}
	}

	/**
	 * Hook method for subclasses to update the View after each step.
	 * Subclasses can override this method.
	 */
	protected void afterServicePoints() {
		// Subclasses can override this method
	}

	/**
	 * Returns the time of the next scheduled event.
	 *
	 * @return time of the next event
	 */
	private double currentTime() {
		return eventList.getNextTime();
	}

	/**
	 * Checks whether the simulation should continue.
	 *
	 * @return true if the clock has not reached the simulation time yet
	 */
	private boolean simulate() {

		Trace.out(
				Trace.Level.INFO,
				"Time is: " + clock.getTime()
		);

		return clock.getTime() < simulationTime;
	}

	/**
	 * Waits for the delay time between simulation steps,
	 * so the user can follow the animation.
	 */
	private void delay() {

		Trace.out(
				Trace.Level.INFO,
				"Delay " + delay
		);

		try {
			sleep(delay);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Things to do before the simulation starts (implemented in MyEngine).
	 */
	protected abstract void initialization();

	/**
	 * Handles one B event (implemented in MyEngine).
	 *
	 * @param t the event to handle
	 */
	protected abstract void runEvent(Event t);

	/**
	 * Things to do when the simulation ends (implemented in MyEngine).
	 */
	protected abstract void results();
}
