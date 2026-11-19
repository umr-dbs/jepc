/**
 * 
 */
package de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton;

import java.util.ArrayList;
import java.util.List;

import de.umr.event.Event;
import de.umr.event.impl.SimpleEvent;
import de.umr.event.impl.SystemTimeEvent;
import de.umr.expressions.definition.bindings.Binding;
import de.umr.expressions.translation.bindings.BoundVariables;
import de.umr.expressions.translation.bindings.NoSuchBindingException;
import de.umr.jepc.v2.api.epa.pattern.Output;
import de.umr.jepc.v2.api.epa.pattern.symbol.Symbol;
import de.umr.jepc.v2.api.epa.pattern.symbol.Symbols;

/**
 * Helper to assemble output events from a set of situations.
 * The values to retrieve as well as their positions inside the 
 * output-event are precomputed in order to efficiently build
 * those outputs.
 * @author Michael Körber
 *
 */
public final class OutputMapping {
    
    /**
     * Remembers for each attribute the index of the 
     * corresponding aggregate
     */
    private int[] outputToBindingIdx;
    
    public OutputMapping(Symbols definitions, Output output ) {
    	this.outputToBindingIdx = new int[output.getSize()];
    	List<Binding> bindings = new ArrayList<>();
    	for ( Symbol s : definitions ) {
    		s.getBindings().forEach(bindings::add);
    	}
    	
    	int count = 0; 
        for ( String var : output ) {
            for ( int i = 0; i < bindings.size(); i++ ) {
            	if ( bindings.get(i).getName().equalsIgnoreCase(var) )
            		outputToBindingIdx[count++] = i;
            }
        }
    }
    
    /**
     * Constructs an output event from the given set of situations
     * @param workingset the temporal configuration to create an output event for
     * @param currentTime the current stream time
     * @return the event to output
     * @throws NoSuchBindingException
     */
    public final Event create(BoundVariables variables, long currentTime, long startingSystemTime, long endingSystemTime ) throws NoSuchBindingException {
        Object[] payload = new Object[outputToBindingIdx.length];
        for ( int i = 0; i < outputToBindingIdx.length; i++ ) {
        	payload[i] = variables.get(outputToBindingIdx[i]);
        }
        return new SystemTimeEvent(payload, currentTime, currentTime+1, startingSystemTime, endingSystemTime);
    }

}
