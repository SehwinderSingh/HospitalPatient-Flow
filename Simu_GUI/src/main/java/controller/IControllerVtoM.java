package controller;

// Methods the window uses to control the simulation
public interface IControllerVtoM {
	public void startSimulation();
	public void increaseSpeed();
	public void decreaseSpeed();
	public void showSavedRuns();
	public void pauseSimulation();
	public void resumeSimulation();
	public void stopSimulation();
}