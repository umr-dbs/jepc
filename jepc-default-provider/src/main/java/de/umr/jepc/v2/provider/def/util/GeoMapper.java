/*
 * Copyright (c) 2012, 2013, 2014
 * Database Research Group, University of Marburg.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package de.umr.jepc.v2.provider.def.util;

import java.util.ArrayList;
import java.util.List;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;

import de.umr.event.Event;
import de.umr.event.impl.SimpleEvent;
import de.umr.event.schema.Attribute;
import de.umr.event.schema.Attribute.DataType;
import de.umr.event.schema.EventSchema;

/**
 * Two way mapper for geometric attributes:<br>
 * WKT <=> Native
 * 
 * @author Michael Körber
 *
 */
public class GeoMapper {

	/**
	 * The reader for parsing WKT
	 */
	private final WKTReader	reader;

	/**
	 * The length of input events
	 */
	private final int		inputLength;

	/**
	 * The indices of geometry attributes
	 */
	private final int[]		geoIndices;

	/**
	 * Constructs a new GeoMapper-instance
	 * 
	 * @param inputSchema
	 *            the schema of incoming events
	 * @param schemacount
	 *            the length of the schema of incoming events
	 */
	public GeoMapper(EventSchema schema) {
		this(schema, new GeometryFactory());
	}

	/**
	 * Constructs a new GeoMapper-instance
	 * 
	 * @param inputSchema
	 *            the schema of incoming events
	 * @param schemacount
	 *            the length of the schema of incoming events
	 * @param factory
	 *            the geometry-factory to use
	 */
	public GeoMapper(EventSchema schema, GeometryFactory factory) {
		this.inputLength = schema.getNumAttributes();
		this.reader = new WKTReader(factory);

		// Collect geometry indices
		List<Integer> indices = new ArrayList<Integer>();
		int k = 0;
		for (Attribute a : schema) {
			if ( a.getType() == DataType.GEOMETRY )
				indices.add(k);
			k++;
		}

		if ( !indices.isEmpty() ) {
			geoIndices = new int[indices.size()];
			for (int i = 0; i < geoIndices.length; i++) {
				geoIndices[i] = indices.get(i);
			}
		}
		else {
			geoIndices = null;
		}
	}

	/**
	 * Maps incoming events (WKT => Native)
	 * 
	 * @param event
	 *            the event to process
	 * @return the result. Is the same object if no transformation was
	 *         necessary.
	 */
	public Object[] mapIncoming(Object[] event) {
		if ( geoIndices == null || geoIndices.length == 0 )
			return event;
		else {
			boolean transform = false;
			for (int gi : geoIndices) {
				transform |= event[gi].getClass() == String.class;
			}
			if ( !transform )
				return event;

			Object[] res = new Object[inputLength];
			System.arraycopy(event, 0, res, 0, inputLength);
			for (int i : geoIndices) {
				if ( res[i] instanceof Geometry )
					continue;
				try {
					res[i] = reader.read(res[i].toString());
				}
				catch (ParseException e) {
					throw new IllegalArgumentException("Illegal WKT-String", e);
				}
			}
			return res;
		}
	}

	/**
	 * Maps outgoing events (Native => WKT)
	 * 
	 * @param event
	 *            the event to process
	 * @return the result. Is the same object if no transformation was
	 *         necessary.
	 */
	public Event mapOutgoing(Event event) {
		if ( geoIndices == null )
			return event;
		else {
			int payloadlen = event.getNumberOfAttributes();
			Object[] payload = new Object[payloadlen];
			for (int i = 0; i < payloadlen; i++)
				payload[i] = event.get(i);

			for (int i : geoIndices) {
				if ( payload[i] instanceof Geometry ) {
					payload[i] = ((Geometry) payload[i]).toText();
				}
			}
			return new SimpleEvent(payload, event.getT1(), event.getT2());
		}
	}

}
