package de.umr.jepc.v2.api.epa.aggregates;

/**
 * Performs grouping on the given attribute.
 * Groupings can be combined across several attributes.
 * @author Michael Körber
 *
 */
public class Group extends Aggregate {

    private static final long serialVersionUID = 1L;

	/**
	 * @param attribute the name of the attribute to group by
	 */
	public Group(String attribute) {
		super(attribute, attribute);
	}
}
