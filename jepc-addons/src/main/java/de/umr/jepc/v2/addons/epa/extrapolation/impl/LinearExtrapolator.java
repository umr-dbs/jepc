/**
 * 
 */
package de.umr.jepc.v2.addons.epa.extrapolation.impl;

import java.util.Deque;
import java.util.Iterator;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import de.umr.event.Event;
import de.umr.event.schema.Attribute.DataType;
import de.umr.jepc.v2.addons.epa.extrapolation.FieldExtrapolator;

/**
 * @author koerberm
 *
 */
public class LinearExtrapolator implements FieldExtrapolator {
	
	private static final GeometryFactory GF = new GeometryFactory();
	
	private final int fieldIndex;
	
	private final DataType fieldType;
	
	/**
	 * Creates a new LinearExtrapolator instance
	 * @param fieldIndex
	 * @param fieldType
	 */
	public LinearExtrapolator(int fieldIndex, DataType fieldType) {
		if ( fieldType == DataType.STRING ) {
			throw new IllegalArgumentException("Extrapolation of " + fieldType + "-Attributes not supported.");
		}
		
		this.fieldIndex = fieldIndex;
		this.fieldType = fieldType;
	}
	
	/**
	 * @{inheritDoc}
	 */
	@Override
	public int getFieldIndex() {
		return fieldIndex;
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public int getRequiredHistorySize() {
		return 2;
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public Object extrapolate(Deque<Event> history, long timestamp) {
		Iterator<Event> hi = history.descendingIterator();
		Event e2 = hi.next();
		Event e1 = hi.next();
		
		double dt1 = e2.getT1() - e1.getT1();
		double dt2 = timestamp - e2.getT1();
		
		double f = dt2/dt1;
		
		
		switch ( fieldType ) {
			case BYTE: {
				int delta = e2.get(fieldIndex, Byte.class) - e1.get(fieldIndex, Byte.class);
				return (byte) (e2.get(fieldIndex, Byte.class) + delta*f);
			}
			case SHORT: {
				int delta = e2.get(fieldIndex, Short.class) - e1.get(fieldIndex, Short.class);
				return (short) (e2.get(fieldIndex, Short.class) + delta*f);
			}
			case INTEGER: {
				int delta = e2.get(fieldIndex, Integer.class) - e1.get(fieldIndex, Integer.class);
				return (int) (e2.get(fieldIndex, Integer.class) + delta*f);
			}
			case LONG: {
				long delta = e2.get(fieldIndex, Long.class) - e1.get(fieldIndex, Long.class);
				return (e2.get(fieldIndex, Long.class) + delta*f);
			}
			case FLOAT: {
				float delta = e2.get(fieldIndex, Float.class) - e1.get(fieldIndex, Float.class);
				return (float) (e2.get(fieldIndex, Float.class) + delta*f);
			}
			case DOUBLE: {
				double delta = e2.get(fieldIndex, Double.class) - e1.get(fieldIndex, Double.class);
				return (double) (e2.get(fieldIndex, Double.class) + delta*f);
			}
			case GEOMETRY: {
				Geometry g1 = e1.get(fieldIndex, Geometry.class);
				Geometry g2 = e2.get(fieldIndex, Geometry.class);
				
				if ( !((g1 instanceof Point) && (g2 instanceof Point)) )
					throw new IllegalArgumentException("Can only extrapolate points.");
				
				double[] coord = new double[3];
				
				for ( int i = 0; i < coord.length; i++ ) {
					coord[i] =   g2.getCoordinate().getOrdinate(i) + 
								(g2.getCoordinate().getOrdinate(i) - g1.getCoordinate().getOrdinate(i))*f;
				}
				
				return GF.createPoint(new Coordinate(coord[0],coord[1],coord[2]));
			}
			default: {
				throw new IllegalArgumentException("Extrapolation of " + fieldType + "-Attributes not supported.");
			}
		}
	}
	

}
