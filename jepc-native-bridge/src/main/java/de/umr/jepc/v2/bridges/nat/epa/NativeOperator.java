package de.umr.jepc.v2.bridges.nat.epa;

import de.umr.event.Event;
import de.umr.event.schema.EventSchema;
import de.umr.jepc.v2.api.bridge.EPACallback;
import de.umr.jepc.v2.api.bridge.EventChannel;

public interface NativeOperator {
	
	EventSchema getSchema();
	
	void process( EventChannel input, Event event );
	
	void setCallback( EPACallback callback );
	
	void flushState();
}
