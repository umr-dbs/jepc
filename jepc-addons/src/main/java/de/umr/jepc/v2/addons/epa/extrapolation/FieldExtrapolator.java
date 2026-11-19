/**
 * 
 */
package de.umr.jepc.v2.addons.epa.extrapolation;

import java.util.Deque;

import de.umr.event.Event;

/**
 * @author koerberm
 *
 */
public interface FieldExtrapolator {
	
	int getFieldIndex();
	
	int getRequiredHistorySize();
	
	/**
	 * 
	 * @param history History of events ( history[0] being the oldest, history[size-1] being newest
	 * @param timestamp the timestamp to extrapolate to
	 * @return the extrapolated field value
	 */
	Object extrapolate( Deque<Event> history, long timestamp );

}
