
package simu.model;

import simu.framework.IEventType;

// Defines event types used in the hospital simulation
public enum EventType implements IEventType {
	ARR1,  // Patient arrives at the hospital
	DEP1,  // Registration is completed
	DEP2,  // Triage is completed
	DEP3,  // Emergency treatment is completed
	DEP4   // Non-emergency treatment is completed
}
