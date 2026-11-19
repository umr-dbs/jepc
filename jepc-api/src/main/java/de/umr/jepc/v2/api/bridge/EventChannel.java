package de.umr.jepc.v2.api.bridge;

import de.umr.event.Event;
import de.umr.event.schema.EventSchema;

/**
 * Represents an event stream. This is either a stream
 * supplied with external events or the output-stream
 * of an EPA. 
 * @author Michael Körber
 *
 */
public interface EventChannel {
	
	/**
	 * @return the schema of this event stream
	 */
	EventSchema getSchema();

	/**
	 * Pushes the given event into this stream
	 * @param event the event to push
	 */
	void push( Event event );
	
}
