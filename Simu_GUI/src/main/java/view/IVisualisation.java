package view;

/**
 * Methods of the hospital drawing.
 */
public interface IVisualisation {

	/**
	 * Clears the drawing and draws the empty hospital.
	 */
	public void clearDisplay();

	/**
	 * Shows that a new patient has arrived.
	 */
	public void newCustomer();
}
