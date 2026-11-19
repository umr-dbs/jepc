package de.umr.jepc.v2.api.epa.window;

import de.umr.jepc.v2.api.epa.EPA;

/**
 * Representation of a time-based window EPA.
 * @author Michael Körber
 */
public class TimeWindow extends Window {
	
	private static final long serialVersionUID = 1L;

	
	/**
     * @param input The input EPA of this window
     * @param size The size of this window
     */
	public TimeWindow( EPA input, long size ) {
		this(input, size, 1L);
	}
	
	/**
     * @param input The input EPA of this window
     * @param size The size of this window
     * @param slide The jump-size of this window
     */
	public TimeWindow( EPA input, long size, long slide ) {
        super(input, size, slide);
    }

	@Override
	public TimeWindow replaceInput(int idx, EPA input) {
		if ( idx != 0 )
			throw new IllegalArgumentException("Invalid input index: " + idx);
		return new TimeWindow(input,size,slide);
	}
}
