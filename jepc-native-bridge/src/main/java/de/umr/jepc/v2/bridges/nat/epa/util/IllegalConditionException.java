package de.umr.jepc.v2.bridges.nat.epa.util;

import de.umr.event.ex.EPException;

/**
 * Exception thrown if an operator is incompatible with a condition.
 *
 */
public class IllegalConditionException extends EPException {

    private static final long serialVersionUID = 1L;

    public IllegalConditionException(String message, Throwable cause) {
        super(message, cause);
    }

    public IllegalConditionException(String message) {
        super(message);
    }
}
