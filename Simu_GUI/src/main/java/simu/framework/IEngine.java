package simu.framework;

/* Controller uses this interface */
public interface IEngine { // NEW
	public void setSimulationTime(double time);
	public void setDelay(long time);
	public long getDelay();

	// Pause or continue the simulation
	public void setPaused(boolean paused);

	// End the simulation before its time is up
	public void stopSimulation();
}
