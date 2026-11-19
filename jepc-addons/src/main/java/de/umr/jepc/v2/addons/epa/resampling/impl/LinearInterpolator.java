package de.umr.jepc.v2.addons.epa.resampling.impl;

import de.umr.event.Event;
import de.umr.event.schema.Attribute;
import de.umr.jepc.v2.addons.epa.resampling.FieldInterpolator;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;

import java.util.Deque;

public class LinearInterpolator implements FieldInterpolator {
    private static final GeometryFactory GF = new GeometryFactory();
    private final int fieldIndex;
    private final Attribute.DataType dataType;

    public LinearInterpolator(int fieldIndex, Attribute.DataType dataType) {
        if (!dataType.isNumeric() && !(dataType == Attribute.DataType.GEOMETRY)) {
            throw new IllegalArgumentException("Cannot interpolate type " + dataType.name() + " linearly");
        }
        this.fieldIndex = fieldIndex;
        this.dataType = dataType;
    }

    @Override
    public int getFieldIndex() {
        return fieldIndex;
    }

    @Override
    public int getRequiredHistorySize() {
        return 1;
    }

    @Override
    public int getRequiredFutureSize() {
        return 1;
    }

    @Override
    public Object interpolate(Deque<Event> history, Deque<Event> future, long timestamp) {
        final Event e1 = history.getLast();
        if (e1.getT1() == timestamp)
            return e1.get(fieldIndex);
        final Event e2 = future.getFirst();
        if (e2.getT1() == timestamp)
            return e2.get(fieldIndex);

        final double factor = (double) (timestamp - e1.getT1()) / (double) (e2.getT1() - e1.getT1());

        switch (dataType) {
            case BYTE: {
                final byte first = e1.get(fieldIndex, Byte.class);
                final double delta = e2.get(fieldIndex, Byte.class) - first;
                return (byte) (first + factor * delta);
            }
            case SHORT: {
                final short first = e1.get(fieldIndex, Short.class);
                final double delta = e2.get(fieldIndex, Short.class) - first;
                return (short) (first + factor * delta);
            }
            case INTEGER: {
                final int first = e1.get(fieldIndex, Integer.class);
                final double delta = e2.get(fieldIndex, Integer.class) - first;
                return (int) (first + factor * delta);
            }
            case LONG: {
                final long first = e1.get(fieldIndex, Long.class);
                final double delta = e2.get(fieldIndex, Long.class) - first;
                return (long) (first + factor * delta);
            }
            case FLOAT: {
                final float first = e1.get(fieldIndex, Float.class);
                final double delta = e2.get(fieldIndex, Float.class) - first;
                return (float) (first + factor * delta);
            }
            case DOUBLE: {
                final double first = e1.get(fieldIndex, Double.class);
                final double delta = e2.get(fieldIndex, Double.class) - first;
                return first + factor * delta;
            }
            case GEOMETRY: {
                final Geometry g1 = e1.get(fieldIndex, Geometry.class);
                final Geometry g2 = e2.get(fieldIndex, Geometry.class);

                if (!((g1 instanceof Point) && (g2 instanceof Point)))
                    throw new IllegalArgumentException("Can only interpolate points.");

                final double[] coordinates = new double[3];

                for ( int i = 0; i < coordinates.length; i++ ) {
                    final double first = g1.getCoordinate().getOrdinate(i);
                    final double delta = g2.getCoordinate().getOrdinate(i) - g1.getCoordinate().getOrdinate(i);
                    coordinates[i] = first + factor * delta;
                }

                return GF.createPoint(new Coordinate(coordinates[0], coordinates[1], coordinates[2]));
            }
            default:
                throw new IllegalArgumentException("Cannot interpolate type " + dataType + " linearly");
        }
    }
}
