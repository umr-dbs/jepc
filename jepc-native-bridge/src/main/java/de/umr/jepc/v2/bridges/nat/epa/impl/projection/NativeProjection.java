package de.umr.jepc.v2.bridges.nat.epa.impl.projection;

import de.umr.event.Event;
import de.umr.event.impl.SimpleEvent;
import de.umr.event.impl.SystemTimeEvent;
import de.umr.event.schema.Attribute.DataType;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.expressions.definition.Expression;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.translation.EvaluableExpression;
import de.umr.expressions.translation.ExpressionTranslator;
import de.umr.expressions.translation.TranslatorException;
import de.umr.jepc.v2.api.bridge.EPACallback;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.Projection;
import de.umr.jepc.v2.bridges.nat.epa.NativeOperator;

public class NativeProjection implements NativeOperator {
	
	private final EventSchema schema;
	
	private final EvaluableExpression<?>[] expressions;
	
	private EPACallback callback;
	
	public NativeProjection(Projection def, EventChannel input) throws TranslatorException, IncompatibleTypeException, SchemaException {
		this.schema = def.computeOutputSchema(input.getSchema());
		this.expressions = new EvaluableExpression<?>[def.getProjections().length];
		ExpressionTranslator et = new ExpressionTranslator();
		Bindings b = new Bindings();
		for ( int i = 0; i < this.expressions.length; i++ ) {
			final Expression expr = def.getProjections()[i].getExpression();
			final DataType dt = expr.getDataType(input.getSchema(), b);
			if ( dt.isNumeric() )
				this.expressions[i] = et.translate(expr, Number.class, input.getSchema(), b);
			else
				this.expressions[i] = et.translate(expr, dt.getJavaType(), input.getSchema(), b);
		}
	}

	@Override
	public void process(EventChannel input, Event event) {
	    Object[] payload = new Object[expressions.length];
	    for ( int i = 0; i < payload.length; i++ ) {
	        payload[i] = expressions[i].eval(event);
	    }
	    callback.receive( new SystemTimeEvent(payload, event.getT1(), event.getT2(),event.getStartingSystemTime(), event.getEndingSystemTime()) );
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
