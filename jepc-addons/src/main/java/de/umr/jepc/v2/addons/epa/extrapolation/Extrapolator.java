/**
 * 
 */
package de.umr.jepc.v2.addons.epa.extrapolation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import de.umr.event.Event;
import de.umr.event.impl.SimpleEvent;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.expressions.definition.Expression;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.definition.logical.True;
import de.umr.expressions.translation.EvaluableExpression;
import de.umr.expressions.translation.ExpressionTranslator;
import de.umr.expressions.translation.TranslatorException;
import de.umr.expressions.translation.bindings.BoundVariables;
import de.umr.jepc.v2.addons.epa.extrapolation.impl.LVCFExtrapolator;
import de.umr.jepc.v2.api.epa.pattern.Partition;
import de.umr.jepc.v2.api.util.EventPartitioner;

/**
 * @author koerberm
 *
 */
public class Extrapolator {
	
	private final boolean dedup;
	
	private final boolean alwaysExtrapolate;
	
	private final EvaluableExpression<? extends Boolean> extrapolationCondition; 

	private final int maxHistorySize;
	
	private final FieldExtrapolator[] extrapolators;
	
	private final EventPartitioner partitioner;
	
	private final Map<Object, Deque<Event>> historyMap = new HashMap<>();
	
	public Extrapolator( EventSchema in, boolean dedup, Expression condition, Partition p, FieldExtrapolator... extrapolators ) throws IncompatibleTypeException, TranslatorException {
		this(in, dedup, condition, p, Arrays.asList(extrapolators));
	}
	
	public Extrapolator( EventSchema in, boolean dedup, Expression condition, Partition p, List<FieldExtrapolator> extrapolators ) throws IncompatibleTypeException, TranslatorException {
		
		this.extrapolators = new FieldExtrapolator[in.getNumAttributes()];
		this.dedup = dedup;
		this.alwaysExtrapolate = (condition instanceof True);
		this.extrapolationCondition = ExpressionTranslator.INSTANCE.translate(condition, Boolean.class, in, new Bindings() );
		
		int maxHistory = 0;
		
		// Set LVCF as default
		for ( int i = 0; i < this.extrapolators.length; i++ ) {
			this.extrapolators[i] = new LVCFExtrapolator(i);
		}
		
		// Set user defined extrapolators
		for ( FieldExtrapolator fe : extrapolators ) {
			this.extrapolators[fe.getFieldIndex()] = fe;
		}
		
		// Calculate maxHistory size
		for ( FieldExtrapolator fe : this.extrapolators ) {
			maxHistory = Math.max(maxHistory, fe.getRequiredHistorySize());
		}
		this.maxHistorySize = maxHistory;		
		
		// Create partitioner
		this.partitioner = new EventPartitioner(in, p);
	}
	
	public void update( Event e ) {
		Object key = partitioner.buildKey(e);
		
		Deque<Event> history = historyMap.get(key);
		if ( history == null ) {
			history = new ArrayDeque<Event>(this.maxHistorySize);
			historyMap.put(key, history);
			history.add(e);
		}
		else if ( !dedup ) {
			history.add(e);
		}
		// We keep the first element
		else if ( !payloadEquals(e, history.peekLast() ) ){
			history.add(e);
		}
		
		if ( history.size() > this.maxHistorySize )
			history.pollFirst();
	}
	
	private boolean payloadEquals( Event e1, Event e2 ) {
		if ( e1.getNumberOfAttributes() != e2.getNumberOfAttributes() )
			return false;
		
		for ( int i = 0; i < e1.getNumberOfAttributes(); i++ ) {
			if ( !e1.get(i).equals(e2.get(i)) )
				return false;
		}
		return true;
	}
	
	public Iterator<Event> extrapolateTo( long timestamp ) {
		
		final Iterator<Deque<Event>> hi = historyMap.values().iterator();
		
		return new Iterator<Event>() {
			
			private Event next = computeNext();
			
			private Event computeNext() {
				while ( hi.hasNext() ) {
					Deque<Event> history = hi.next();

					if ( history.size() >= maxHistorySize && checkExtrapolationCondition(history) ) {
						Object[] payload = new Object[extrapolators.length];
						for ( int i = 0; i < payload.length; i++ ) {
							payload[i] = extrapolators[i].extrapolate(history, timestamp);
						}
						return new SimpleEvent( payload, timestamp );
					}
				}
				return null;
			}

			@Override
			public boolean hasNext() {
				return next != null;
			}

			@Override
			public Event next() {
				Event result = next;
				next = computeNext();
				return result;
			}
			
		};
	}
	
	private boolean checkExtrapolationCondition( Deque<Event> history ) {
		if ( alwaysExtrapolate ) 
			return true;
		
		// Make event match
		Event recent = history.pollLast();
		List<Event> others = new ArrayList<Event>(history);
		
		// Re-add last
		history.add(recent);
		
		return extrapolationCondition.eval(others, recent, new BoundVariables(0));
	}

}
