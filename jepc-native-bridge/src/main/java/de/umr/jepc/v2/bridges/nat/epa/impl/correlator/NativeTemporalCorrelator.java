/*
 * Copyright (c) 2012, 2013, 2014, 2015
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

package de.umr.jepc.v2.bridges.nat.epa.impl.correlator;

import de.umr.event.Event;
import de.umr.event.impl.CompoundEvent;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.translation.EvaluableExpression;
import de.umr.expressions.translation.ExpressionTranslator;
import de.umr.expressions.translation.TranslatorException;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.Correlator;

import java.util.Iterator;

/**
 * Implementation of a native binary join over data streams for JEPC.
 * Joins are evaluated on the temporal dimension first.
 */
public class NativeTemporalCorrelator extends NativeCorrelator {

	/**
	 * Predicate which determines if a pair of given events should be joined.
	 * This predicate is user defined and given by the constructor.
	 */
	private final EvaluableExpression<? extends Boolean> joinPredicate;
	private final IntervalSweepArea statusLeft;
	private final IntervalSweepArea statusRight;

	public NativeTemporalCorrelator(Correlator def, EventChannel left, EventChannel right) throws TranslatorException, IncompatibleTypeException, SchemaException {
		super(def, left, right);
		this.joinPredicate = ExpressionTranslator.INSTANCE.translate(def.getCondition(), Boolean.class, this.outputSchema, new Bindings());
		this.statusLeft = new IntervalSweepArea();
		this.statusRight = new IntervalSweepArea();
	}

	@Override
	protected void processLeft(Event event) {
		statusLeft.add(event);

		// Fix this event in the access object
		CompoundEvent access = new CompoundEvent();
		access.setE1(event);

		// Remove all expired events from the right sweep-area
		statusRight.removeWithEndTimeStampLQ(event.getT1());

		// Iterate all potential right partners
		Iterator<Event> iterator = statusRight.queryStartTimestampLess(event.getT2());
		while (iterator.hasNext()) {
			Event potentialPartner = iterator.next();
			access.setE2(potentialPartner);
			if (joinPredicate.eval(access))
				out.add(access.materialize());
		}
	}

	@Override
	protected void processRight(Event event) {
		statusRight.add(event);

		// Fix this event in the access object
		CompoundEvent access = new CompoundEvent();
		access.setE2(event);

		// Remove all expired events from the left sweep-area
		statusLeft.removeWithEndTimeStampLQ(event.getT1());

		// Iterate all potential right partners
		Iterator<Event> iterator = statusLeft.queryStartTimestampLess(event.getT2());
		while (iterator.hasNext()) {
			Event potentialPartner = iterator.next();
			access.setE1(potentialPartner);
			if (joinPredicate.eval(access))
				out.add(access.materialize());
		}
	}

}
