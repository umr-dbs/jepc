/**
 * 
 */
package de.umr.jepc.v2.api.epa.aggregates.spatial;

import de.umr.jepc.v2.api.epa.aggregates.Aggregate;


//TODO: Refactor: This should be ST_LineMerge and temporal should be detected automatically in the bridge.
public class TemporalLineStringMerge extends Aggregate {

	/** The serialVersionUID */
	private static final long serialVersionUID = 1L;

	/**
	 * Creates a new Trajectory instance
	 * @param attributeIn
	 * @param attributeOut
	 */
	public TemporalLineStringMerge(String attributeIn, String attributeOut) {
		super(attributeIn, attributeOut);
	}
}
