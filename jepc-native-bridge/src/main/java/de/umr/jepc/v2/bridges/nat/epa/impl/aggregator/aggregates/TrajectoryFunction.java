/**
 * 
 */
package de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;

/**
 * @author koerberm
 *
 */
public class TrajectoryFunction implements AggregateFunction<List<Coordinate>, LineString, Geometry> {

	/** The serialVersionUID */
	private static final long serialVersionUID = 1L;
	
	private static final GeometryFactory GF   = new GeometryFactory();

	/**
	 * @{inheritDoc}
	 */
	@Override
	public List<Coordinate> fInit() {
		return Collections.emptyList();
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public List<Coordinate> fInit(Geometry initialValue) {
		return Collections.singletonList(initialValue.getCentroid().getCoordinate());
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public List<Coordinate> fMerge(List<Coordinate> left, List<Coordinate> right) {
		List<Coordinate> result = new ArrayList<>(left);
		result.addAll(right);
		return result;
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public LineString fEval(List<Coordinate> value, long counter) {
		if ( value.size() == 1 ) {
			Coordinate c = value.get(0);
			return GF.createLineString( new Coordinate[] {c, c} );
		}
		else
			return GF.createLineString( value.toArray(new Coordinate[value.size()] ) );
	}
}
