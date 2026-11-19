package de.umr.jepc.v2.api.epa.window;

import de.umr.jepc.v2.api.epa.EPA;

/**
 * Representation of a count based window EPA.
 * This means that the window always holds N events and jumps
 * JUMP units on each update.
 * @author Michael Körber
 *
 */
public class CountWindow extends Window {
	
	private static final long serialVersionUID = 1L;

	/**
     * @param input The input EPA of this window
     * @param size The size of this window
     */
	public CountWindow( EPA input, long size ) {
		this( input, size, 1L );
	}
	
	/**
     * @param input The input EPA of this window
     * @param size The size of this window
     * @param jump The jump-size of this window
     */
	public CountWindow( EPA input, long size, long jump ) {
        super(input, size, jump);
    }

	@Override
	public CountWindow replaceInput(int idx, EPA input) {
		if ( idx != 0 )
			throw new IllegalArgumentException("Invalid input index: " + idx);
		return new CountWindow(input,size,slide);
	}
}
