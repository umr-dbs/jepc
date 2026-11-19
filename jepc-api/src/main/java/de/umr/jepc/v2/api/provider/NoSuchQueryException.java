package de.umr.jepc.v2.api.provider;

import de.umr.event.ex.EPException;

/**
 * Indicates that a query referenced by a user action
 * is not defined. 
 * @author Michael Körber
 *
 */
public class NoSuchQueryException extends EPException {

	private static final long serialVersionUID = 1L;

	public NoSuchQueryException(String message) {
		super(message);
	}

	public NoSuchQueryException(String message, Throwable cause) {
		super(message, cause);
	}
}
