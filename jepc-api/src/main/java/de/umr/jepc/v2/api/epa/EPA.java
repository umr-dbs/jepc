package de.umr.jepc.v2.api.epa;

import java.io.Serializable;

import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;

/**
 * Abstract representation of event processing agents (EPA).
 * @author Michael Körber
 */
public interface EPA extends Serializable {
    
    /** A window has no input EPAs */
	EPA[] EMPTY_EPA_ARRAY = {};

	/**
	 * @return all input EPAs of this EPA
	 */
	EPA[] getInputEPAs();
	
	/**
	 * Changes the idx-th input of this EPA 
	 * @param idx the input index to change
	 * @param input the new input EPA
	 */
	void setInput(int idx, EPA input);
	
	default int getDepth() {
		int childDepth = 0;
		for ( EPA c : getInputEPAs() )
			childDepth = Math.max(childDepth, c.getDepth());
		return 1 + childDepth;
	}
	
	
	/**
	 * @param inputSchemas the schemas of the input event streams
	 * @return the output schema of this epa
	 */
	EventSchema computeOutputSchema( EventSchema... inputSchemas ) throws SchemaException, IncompatibleTypeException;

	/**
	 * Replaces the input EPA at index idx with the
	 * given one and returns a new instance of this EPA.
	 * This instance is not modified.
	 * @param idx The index of the input to replace.
	 * @param input The new input EPA.
	 * @return A new EPA with replaced input at index idx.
	 */
	EPA replaceInput(int idx, EPA input);

}