package simu.model;

import simu.framework.IEventType;
public enum EventType implements IEventType {
	ARRIVAL, REGISTRATION_END, TRIAGE_END, EMERGENCY_END, NON_EMERGENCY_END;
}
