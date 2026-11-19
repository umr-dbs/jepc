package de.umr.jepc.v2.api.provider;

import de.umr.event.ex.EPException;

/**
 * Exception thrown if a stream or a query is registered more than once.
 * @author Michael Körber
 *
 */
public class AlreadyRegisteredException extends EPException {

	private static final long serialVersionUID = 1L;

	public AlreadyRegisteredException(String message, Throwable cause) {
		super(message, cause);
	}

	public AlreadyRegisteredException(String message) {
		super(message);
	}
}
