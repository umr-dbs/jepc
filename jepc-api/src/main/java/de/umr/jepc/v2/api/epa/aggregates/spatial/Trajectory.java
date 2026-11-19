/**
 * 
 */
package de.umr.jepc.v2.api.epa.aggregates.spatial;

import de.umr.jepc.v2.api.epa.aggregates.Aggregate;


/**
 * @author koerberm
 *
 */
public class Trajectory extends Aggregate {

	/** The serialVersionUID */
	private static final long serialVersionUID = 1L;
	
	/**
	 * Creates a new Trajectory instance
	 * @param attributeIn
	 * @param attributeOut
	 */
	public Trajectory(String attributeIn, String attributeOut) {
		super(attributeIn, attributeOut);
	}
}
