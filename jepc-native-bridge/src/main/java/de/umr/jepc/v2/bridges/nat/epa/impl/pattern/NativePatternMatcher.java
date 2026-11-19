package de.umr.jepc.v2.bridges.nat.epa.impl.pattern;

import java.util.HashMap;
import java.util.Map;

import de.umr.event.Event;
import de.umr.event.ex.EPRuntimeException;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.expressions.translation.TranslatorException;
import de.umr.jepc.v2.api.bridge.EPACallback;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.PatternMatcher;
import de.umr.jepc.v2.api.util.EventPartitioner;
import de.umr.jepc.v2.bridges.nat.epa.NativeOperator;
import de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton.AutomatonPatternMatcher;
import de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton.AutomatonState;

public class NativePatternMatcher implements NativeOperator {


	private final EventSchema schemaOut;

	private final EventPartitioner partitioner;

	private final AutomatonPatternMatcher matcher;

	/** The map of partition-keys to partitions */
	private final Map<Object, AutomatonState> partitions = new HashMap<>();

	public NativePatternMatcher(PatternMatcher def, EventChannel input) throws SchemaException, IncompatibleTypeException, TranslatorException {
		this.schemaOut = def.computeOutputSchema(input.getSchema());
		this.partitioner = new EventPartitioner(input.getSchema(), def.getPartitionBy());
		this.matcher = new AutomatonPatternMatcher(input.getSchema(), def);
	}
	
	private AutomatonState getPartition( Object key ) {
		AutomatonState result = partitions.get(key);
		if ( result == null ) {
			result = matcher.createEmptyState();
			partitions.put(key, result);
		}
		return result;
	}
	
	@Override
	public void process(EventChannel input, Event event) {
		matcher.match( getPartition(partitioner.buildKey(event)), event );
	}

	@Override
	public void setCallback(EPACallback callback) {
		this.matcher.setCallback(callback);
	}

	@Override
	public EventSchema getSchema() {
		return schemaOut;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void flushState() {
	}

	public void clearState() {
		partitions.clear();
	}

}
