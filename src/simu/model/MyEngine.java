package simu.model;
import eduni.distributions.Negexp;
import simu.framework.*;

public class MyEngine extends Engine {
	private ArrivalProcess arrivalProcess;
	private ServicePoint[] servicePoints;

	// index numbers of the service points (easier to read than 0, 1, 2, 3)
	private static final int REGISTRATION = 0;
	private static final int TRIAGE = 1;
	private static final int EMERGENCY = 2;
	private static final int NON_EMERGENCY = 3;

	private static final double EMERGENCY_PROBABILITY = 0.3;	// 30 % of patients are emergency patients

	private int arrivedCount = 0;
	private int completedCount = 0;

	/**
	 * Service points and random number generators are created here.
	 * Exponential distribution (Negexp) is used for arrivals and service times
	 * for now. Final distributions and values will be decided later.
	 */
	public MyEngine() {
		servicePoints = new ServicePoint[4];

		servicePoints[REGISTRATION]  = new ServicePoint(new Negexp(3), eventList, EventType.REGISTRATION_END);
		servicePoints[TRIAGE]        = new ServicePoint(new Negexp(4), eventList, EventType.TRIAGE_END);
		servicePoints[EMERGENCY]     = new ServicePoint(new Negexp(12), eventList, EventType.EMERGENCY_END);
		servicePoints[NON_EMERGENCY] = new ServicePoint(new Negexp(6), eventList, EventType.NON_EMERGENCY_END);

		arrivalProcess = new ArrivalProcess(new Negexp(5), eventList, EventType.ARRIVAL);
	}

	@Override
	protected void initialize() {	// First arrival in the system
		arrivalProcess.generateNextEvent();
	}

	@Override
	protected void runEvent(Event t) {  // B phase events
		Customer a;

		switch ((EventType)t.getType()) {
		case ARRIVAL:
			servicePoints[REGISTRATION].addQueue(new Customer());
			arrivedCount++;
			arrivalProcess.generateNextEvent();
			break;

		case REGISTRATION_END:
			a = servicePoints[REGISTRATION].removeQueue();
			servicePoints[TRIAGE].addQueue(a);
			break;

		case TRIAGE_END:
			a = servicePoints[TRIAGE].removeQueue();
			if (Math.random() < EMERGENCY_PROBABILITY) {
				a.setEmergency(true);
				Trace.out(Trace.Level.INFO, "Patient #" + a.getId() + " goes to EMERGENCY treatment");
				servicePoints[EMERGENCY].addQueue(a);
			} else {
				a.setEmergency(false);
				Trace.out(Trace.Level.INFO, "Patient #" + a.getId() + " goes to NON-EMERGENCY treatment");
				servicePoints[NON_EMERGENCY].addQueue(a);
			}
			break;

		case EMERGENCY_END:
			a = servicePoints[EMERGENCY].removeQueue();
			exitHospital(a);
			break;

		case NON_EMERGENCY_END:
			a = servicePoints[NON_EMERGENCY].removeQueue();
			exitHospital(a);
			break;
		}
	}

	/**
	 * Patient leaves the hospital after treatment
	 */
	private void exitHospital(Customer a) {
		a.setRemovalTime(Clock.getInstance().getClock());
		completedCount++;
		a.reportResults();
	}

	@Override
	protected void tryCEvents() {
		for (ServicePoint p: servicePoints){
			if (!p.isReserved() && p.isOnQueue()){
				p.beginService();
			}
		}
	}

	@Override
	protected void results() {
		System.out.println("\nSimulation ended at " + Clock.getInstance().getClock());
		System.out.println("Patients arrived:   " + arrivedCount);
		System.out.println("Patients completed: " + completedCount);
	}
}
