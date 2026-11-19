
package simu.framework;

import controller.IControllerMtoV;
import simu.model.ServicePoint;

public abstract class Engine extends Thread implements IEngine {

	private double simulationTime = 0; // Time when the simulation will stop
	private long delay = 0;

	private Clock clock; // Reference to the simulation clock

	protected EventList eventList;
	protected ServicePoint[] servicePoints;
	protected IControllerMtoV controller;

	// Constructor
	public Engine(IControllerMtoV controller) {

		this.controller = controller;

		clock = Clock.getInstance();
		eventList = new EventList();

		// Service points are created in the MyEngine class
	}


	// Sets the maximum simulation time
	@Override
	public void setSimulationTime(double time) {
		simulationTime = time;
	}


	// Sets the delay between simulation iterations
	@Override
	public void setDelay(long time) {
		this.delay = time;
	}


	// Returns the current simulation delay
	@Override
	public long getDelay() {
		return delay;
	}


	// Main simulation thread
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


	// Processes all events scheduled at the current time
	private void runBEvents() {

		while (eventList.getNextTime() == clock.getTime()) {
			runEvent(eventList.remove());
		}
	}


	// Checks whether service points can start serving patients
	private void tryCEvents() {

		for (ServicePoint p : servicePoints) {

			if (!p.isReserved() && p.isOnQueue()) {
				p.beginService();
			}
		}
	}


	// Hook method for subclasses to update the View
	protected void afterServicePoints() {
		// Subclasses can override this method
	}


	// Returns the time of the next scheduled event
	private double currentTime() {
		return eventList.getNextTime();
	}


	// Checks whether the simulation should continue
	private boolean simulate() {

		Trace.out(
				Trace.Level.INFO,
				"Time is: " + clock.getTime()
		);

		return clock.getTime() < simulationTime;
	}


	// Adds a real-time delay between simulation iterations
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


	// Methods implemented by the MyEngine subclass
	protected abstract void initialization();

	protected abstract void runEvent(Event t);

	protected abstract void results();
}
