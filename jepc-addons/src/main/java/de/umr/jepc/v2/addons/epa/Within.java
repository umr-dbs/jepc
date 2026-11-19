package de.umr.jepc.v2.addons.epa;

import de.umr.event.Event;
import de.umr.event.ex.EPException;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.EPA;
import de.umr.jepc.v2.api.epa.UserDefinedEPA;

public class Within extends UserDefinedEPA {

    protected final long start;

    protected final long end;

    protected EPA input;

    public Within(EPA input, long start, long end) {
        super(input);
        this.start = start;
        this.end = end;
    }

    /**
     * @return The start time of this within
     */
    public long getStart() { return start; }

    /**
     * @return The end time of this within
     */
    public long getEnd() { return end; }

    @Override
    public void initialize(EventChannel... inputStreams) throws EPException {
    }

    @Override
    public void process(EventChannel input, Event event) {
        if (event.getT1() >= start && event.getT2() <= end)
            publishResult(event);
    }

    @Override
    public void destroy(boolean flush) throws EPException {
    }

    @Override
    public EventSchema computeOutputSchema(EventSchema... inputSchemas) throws SchemaException, IncompatibleTypeException {
        return inputSchemas[0];
    }

    @Override
    public EPA replaceInput(int idx, EPA input) {
        if ( idx != 0 )
            throw new IllegalArgumentException("Invalid input index: " + idx);
        return new Within(input, this.start, this.end);
    }

}