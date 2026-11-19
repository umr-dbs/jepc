/**
 * 
 */
package de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton;

import java.util.ArrayList;
import java.util.List;

import de.umr.event.Event;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.expressions.definition.bindings.Binding;
import de.umr.expressions.definition.bindings.Binding.BindingTime;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.translation.EvaluableExpression;
import de.umr.expressions.translation.ExpressionTranslator;
import de.umr.expressions.translation.TranslatorException;
import de.umr.expressions.translation.bindings.BoundVariables;
import de.umr.expressions.translation.bindings.EVBinding;
import de.umr.expressions.translation.bindings.EVBindings;
import de.umr.jepc.v2.api.epa.pattern.symbol.Symbol;

/**
 * @author koerberm
 *
 */
public class EVSymbol {
	
	public static EVSymbol create(Symbol symbol, EventSchema schema, Bindings previousBindings ) throws TranslatorException, IncompatibleTypeException {
		EvaluableExpression<? extends Boolean> condition = ExpressionTranslator.INSTANCE.translate(symbol.getCondition(), Boolean.class, schema, previousBindings);
		
		List<EVBinding> bindings = new ArrayList<EVBinding>(symbol.getBindings().getNumberOfBindings());
		
		for ( Binding b : symbol.getBindings() ) {
			bindings.add( ExpressionTranslator.INSTANCE.translateVariableBinding(b, schema, previousBindings) );
		}
		
		return new EVSymbol(symbol.getId(), condition, new EVBindings(bindings.toArray(new EVBinding[bindings.size()])), previousBindings.getNumberOfBindings() );
	}
	
	
	
	private final char id;
	
	private final EvaluableExpression<? extends Boolean> condition;
	
	private final EVBindings bindings;
	
	private final int bindingsOffset;

	/**
	 * Creates a new EVSymbol instance
	 * @param id
	 * @param condition
	 * @param bindings
	 */
	public EVSymbol(char id, EvaluableExpression<? extends Boolean> condition, EVBindings bindings, int bindingOffset) {
		this.id = id;
		this.condition = condition;
		this.bindings = bindings;
		this.bindingsOffset = bindingOffset;
	}

	
	/**
	 * @return the id
	 */
	public char getId() {
		return this.id;
	}

	
	/**
	 * @return the condition
	 */
	public EvaluableExpression<? extends Boolean> getCondition() {
		return this.condition;
	}

	
	/**
	 * @return the bindings
	 */
	public EVBindings getBindings() {
		return this.bindings;
	}
	
	public void updateBindings( Event event, BoundVariables variables ) {
		for ( int i = 0; i < bindings.getNumberOfBindings(); i++ ) {
			EVBinding evb = bindings.getBinding(i);
			if ( evb.getBindingTime() == BindingTime.INCREMENTAL || variables.get(bindingsOffset+i) == null )
				variables.bind(bindingsOffset+i, evb.getExpression().eval(event, variables));
		}
	}

	//TODO: Dirty Hack
	public void updateBindings( List<Event> previousEvents, Event event, BoundVariables variables ) {
		for ( int i = 0; i < bindings.getNumberOfBindings(); i++ ) {
			EVBinding evb = bindings.getBinding(i);
			if ( evb.getBindingTime() == BindingTime.INCREMENTAL || variables.get(bindingsOffset+i) == null )
				variables.bind(bindingsOffset+i, evb.getExpression().eval(previousEvents, event, variables));
		}
	}
	
}
