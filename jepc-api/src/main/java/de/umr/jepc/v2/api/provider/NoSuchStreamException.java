package de.umr.jepc.v2.api.provider;

import de.umr.event.ex.EPException;

/**
 * Indicates that a stream referenced by a user action
 * is not defined. 
 * @author Michael Körber
 *
 */
public class NoSuchStreamException extends EPException {

	private static final long serialVersionUID = 1L;

	public NoSuchStreamException(String message) {
		super(message);
	}

	public NoSuchStreamException(String message, Throwable cause) {
		super(message, cause);
	}
}
