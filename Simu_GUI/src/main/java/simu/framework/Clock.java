package simu.framework;

/**
 * The clock of the simulation. There is only one clock in the whole program,
 * so every class gets it with getInstance().
 */
public class Clock {

	/** The current simulation time */
	private double time;

	/** The only clock object */
	private static Clock instance;

	/**
	 * Creates the clock at time 0. It is private so that no one else can make a second clock.
	 */
	private Clock(){
		time = 0;
	}

	/**
	 * Returns the clock. Makes it the first time it is needed.
	 *
	 * @return the only clock object
	 */
	public static Clock getInstance(){
		if (instance == null){
			instance = new Clock();
		}
		return instance;
	}

	/**
	 * Moves the clock to a new time.
	 *
	 * @param time the new simulation time
	 */
	public void setTime(double time){
		this.time = time;
	}

	/**
	 * Returns the current simulation time.
	 *
	 * @return the current time
	 */
	public double getTime(){
		return time;
	}
}
