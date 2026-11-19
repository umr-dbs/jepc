package de.umr.jepc.v2.bridges.nat.epa.impl.filter;

import de.umr.event.Event;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.translation.EvaluableExpression;
import de.umr.expressions.translation.ExpressionTranslator;
import de.umr.expressions.translation.TranslatorException;
import de.umr.jepc.v2.api.bridge.EPACallback;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.Filter;
import de.umr.jepc.v2.bridges.nat.epa.NativeOperator;

public class NativeFilter implements NativeOperator {
	
	private final EventSchema schema;
	
	private final EvaluableExpression<? extends Boolean> condition;
	
	private EPACallback callback;
	
	public NativeFilter(Filter def, EventChannel input) throws TranslatorException, IncompatibleTypeException {
		this.schema = def.computeOutputSchema(input.getSchema());
		this.condition = ExpressionTranslator.INSTANCE.translate(def.getCondition(), Boolean.class, input.getSchema(), new Bindings());
	}

	@Override
	public void process(EventChannel input, Event event) {
		if ( condition.eval(event) )
			callback.receive(event);
	}

	@Override
	public void setCallback(EPACallback callback) {
		this.callback = callback;
	}

	@Override
	public EventSchema getSchema() {
		return schema;
	}

	/**
	 * @{inheritDoc}
	 */
	@Override
	public void flushState() {
	}

}
