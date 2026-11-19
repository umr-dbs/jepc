package de.umr.jepc.v2.bridges.nat.epa.impl.correlator;

import de.umr.event.Event;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.jepc.v2.api.bridge.EPACallback;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.Correlator;
import de.umr.jepc.v2.bridges.nat.epa.NativeOperator;
import de.umr.jepc.v2.bridges.nat.epa.util.AscTimestampComparator;

import java.util.PriorityQueue;


/**
 * Implementation of a native binary join over data streams for JEPC. For
 * conceptual issues see Jürgen Krämer. Continuous Queries over Data Streams –
 * Semantics and Implementation. <br>
 *
 * @author Michael Körber
 */
public abstract class NativeCorrelator implements NativeOperator {

    private final EventChannel left;

    private final EventChannel right;

    protected final EventSchema outputSchema;

    protected final PriorityQueue<Event> out;
    // Clocks of the input-streams
    private long minTStartL = Long.MIN_VALUE;
    private long minTStartR = Long.MIN_VALUE;

    private EPACallback callback;

    public NativeCorrelator(Correlator def, EventChannel left, EventChannel right) throws IncompatibleTypeException, SchemaException {
        this.left = left;
        this.right = right;
        this.outputSchema = def.computeOutputSchema(left.getSchema(),right.getSchema());
        this.out = new PriorityQueue<>(new AscTimestampComparator());
    }

    @Override
    public EventSchema getSchema() {
        return outputSchema;
    }

    @Override
    public void setCallback(EPACallback callback) {
        this.callback = callback;
    }

    @Override
    public void process(EventChannel input, Event event) {
        if ( input == left )
            pushLeft(event);
        if ( input == right )
            pushRight(event);
    }

    /**
     * Called for incoming events on the left side
     *
     * @param event
     *            the incoming event
     */
    private void pushLeft(Event event){
        processLeft(event);

        if (event.getT1() >= minTStartL) {
            minTStartL = event.getT1();
            // Flush only if necessary
            // if (tstart <= minTStartR || rightRelation)
            flushInternal();
        }
    }

    /**
     * Called for incoming events on the left side
     *
     * @param event
     *            the incoming event
     */
    private void pushRight(Event event){
        processRight(event);

        if (event.getT1() >= minTStartR) {
            minTStartR = event.getT1();
            // Flush only if necessary
            // if (tstart <= minTStartL || leftRelation )
            flushInternal();
        }
    }

    /**
     * Processing incoming events on the left side
     * @param event the incoming event
     */
    protected abstract void processLeft(Event event);

    /**
     * Processing incoming events on the right side
     * @param event the incoming event
     */
    protected abstract void processRight(Event event);

    /**
     * Flushes the output-heap to the minimum of both input clocks
     */
    protected void flushInternal() {
        long minTS = Math.min(minTStartL, minTStartR);

        while (!out.isEmpty() && out.peek().getT1() <= minTS)
            callback.receive(out.poll());
    }

    public void flushState() {
        while (!out.isEmpty())
            callback.receive(out.poll());
    }

}
