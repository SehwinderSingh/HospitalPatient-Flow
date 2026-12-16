package simu.model;

import simu.framework.IEventType;

/**
 * The different events in our hospital simulation.
 * ARR1 is a patient arriving and DEP1 - DEP5 mean that the service at one
 * service point is finished.
 */
public enum EventType implements IEventType {
	/** Patient arrives at the hospital */
	ARR1,
	/** Registration is completed */
	DEP1,
	/** Triage is completed */
	DEP2,
	/** Emergency treatment is completed */
	DEP3,
	/** Non-emergency treatment is completed */
	DEP4,
	/** Lab tests are completed */
	DEP5
}
