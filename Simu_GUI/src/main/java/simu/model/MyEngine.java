
package simu.model;

import controller.IControllerMtoV;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.ArrivalProcess;
import simu.framework.Clock;
import simu.framework.Engine;
import simu.framework.Event;

public class MyEngine extends Engine {

	private ArrivalProcess arrivalProcess;

	public MyEngine(IControllerMtoV controller) {
		super(controller);

		// Create four service points for the hospital
		servicePoints = new ServicePoint[4];

		// Service Point 1: Registration
		servicePoints[0] = new ServicePoint(
				new Normal(10, 6), eventList, EventType.DEP1);

		// Service Point 2: Triage
		servicePoints[1] = new ServicePoint(
				new Normal(10, 10), eventList, EventType.DEP2);

		// Service Point 3: Emergency Treatment
		servicePoints[2] = new ServicePoint(
				new Normal(15, 5), eventList, EventType.DEP3);

		// Service Point 4: Non-emergency Treatment
		servicePoints[3] = new ServicePoint(
				new Normal(5, 3), eventList, EventType.DEP4);

		// Create the patient arrival process
		arrivalProcess = new ArrivalProcess(
				new Negexp(15, 5), eventList, EventType.ARR1);
	}

	@Override
	protected void initialization() {

		// Schedule the first patient arrival
		arrivalProcess.generateNext();
	}

	@Override
	protected void runEvent(Event t) {

		Customer patient;
		boolean emergency;

		// Handle the event according to its type
		switch ((EventType) t.getType()) {

			case ARR1:

				// Randomly determine the patient's type
				// 20% emergency patients and 80% non-emergency patients
				emergency = Math.random() < 0.20;

				// Create a new patient
				patient = new Customer(emergency);

				// Print the patient's type
				System.out.println(
						"Patient " + patient.getId()
								+ (emergency ? " is an EMERGENCY patient"
								: " is a NON-EMERGENCY patient")
				);

				// All patients first enter the registration queue
				servicePoints[0].addQueue(patient);

				// Schedule the next patient arrival
				arrivalProcess.generateNext();

				// Notify the GUI about the new patient
				controller.visualiseCustomer();

				break;

			case DEP1:

				// Registration is completed
				patient = servicePoints[0].removeQueue();

				// Send the patient to the triage queue
				servicePoints[1].addQueue(patient);

				break;

			case DEP2:

				// Triage is completed
				patient = servicePoints[1].removeQueue();

				if (patient.isEmergency()) {

					// Send the patient to emergency treatment
					servicePoints[2].addQueue(patient);

					System.out.println(
							"Patient " + patient.getId()
									+ " entered Emergency Treatment Queue"
					);

				} else {

					// Send the patient to non-emergency treatment
					servicePoints[3].addQueue(patient);

					System.out.println(
							"Patient " + patient.getId()
									+ " entered Non-emergency Treatment Queue"
					);
				}

				break;

			case DEP3:

				// Emergency treatment is completed
				patient = servicePoints[2].removeQueue();

				// Record the patient's departure time
				patient.setRemovalTime(Clock.getInstance().getTime());

				// Report the patient's results
				patient.reportResults();

				break;

			case DEP4:

				// Non-emergency treatment is completed
				patient = servicePoints[3].removeQueue();

				// Record the patient's departure time
				patient.setRemovalTime(Clock.getInstance().getTime());

				// Report the patient's results
				patient.reportResults();

				break;
		}
	}

	@Override
	protected void results() {

		// Send the simulation ending time to the GUI
		controller.showEndTime(Clock.getInstance().getTime());
	}
}
