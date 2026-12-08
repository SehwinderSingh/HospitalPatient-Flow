
package simu.model;

import simu.framework.IEventType;

// The different events in our hospital simulation
public enum EventType implements IEventType {
	ARR1,  // Patient arrives at the hospital
	DEP1,  // Registration is completed
	DEP2,  // Triage is completed
	DEP3,  // Emergency treatment is completed
	DEP4,  // Non-emergency treatment is completed
	DEP5   // Lab tests are completed
}
