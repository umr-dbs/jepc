/**
 * 
 */
package de.umr.jepc.v2.addons.epa.extrapolation.impl;

import java.util.Deque;

import de.umr.event.Event;
import de.umr.jepc.v2.addons.epa.extrapolation.FieldExtrapolator;

/**
 * @author koerberm
 *
 */
public class LVCFExtrapolator implements FieldExtrapolator {
	
	private final int fieldIndex;
	
	/**
	 * Creates a new LVCFExtrapolator instance
	 * @param fieldIndex
	 */
	public LVCFExtrapolator(int fieldIndex) {
		this.fieldIndex = fieldIndex;
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public int getRequiredHistorySize() {
		return 1;
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public Object extrapolate(Deque<Event> history, long timestamp) {
		return history.getLast().get(fieldIndex);
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public int getFieldIndex() {
		return fieldIndex;
	}

}
