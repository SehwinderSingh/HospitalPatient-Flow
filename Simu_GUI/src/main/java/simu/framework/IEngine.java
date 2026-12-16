package simu.framework;

/**
 * Methods the controller uses to control the simulation engine.
 */
public interface IEngine {

	/**
	 * Sets how long the simulation runs.
	 *
	 * @param time the end time of the simulation
	 */
	public void setSimulationTime(double time);

	/**
	 * Sets the pause between two steps, which controls the speed of the animation.
	 *
	 * @param time the pause in milliseconds
	 */
	public void setDelay(long time);

	/**
	 * Returns the pause between two steps.
	 *
	 * @return the pause in milliseconds
	 */
	public long getDelay();

	/**
	 * Pauses or continues the simulation.
	 *
	 * @param paused true to pause, false to continue
	 */
	public void setPaused(boolean paused);

	/**
	 * Ends the simulation before its time is up. The results are still saved.
	 */
	public void stopSimulation();
}
