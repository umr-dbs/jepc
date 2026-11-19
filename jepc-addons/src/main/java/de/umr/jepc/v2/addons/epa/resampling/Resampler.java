package de.umr.jepc.v2.addons.epa.resampling;

import de.umr.event.Event;
import de.umr.event.ex.EPException;
import de.umr.event.impl.SimpleEvent;
import de.umr.event.schema.Attribute;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.jepc.v2.addons.epa.resampling.impl.LVCFInterpolator;
import de.umr.jepc.v2.addons.epa.resampling.impl.LinearInterpolator;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.EPA;
import de.umr.jepc.v2.api.epa.UserDefinedEPA;

import java.util.*;

/**
 * Takes the given input stream and interpolates results in a fixed interval using an {@link FieldInterpolation}
 * for each attribute in the input schema.
 * If no {@link FieldInterpolation} is specified for an attribute, the default is to use a {@link LVCFInterpolator}.
 * Each interpolation method has a required size for known values in the past and future which have to be collected
 * for an evaluation. The maximum for all interpolations is required for the stream.
 * Results are based on a referenceTimestamp, but the first result requires the specified number of history events and
 * will accordingly have a timestamp after that history.
 */
public class Resampler extends UserDefinedEPA {

    /**
     * The reference timestamp from which to start the resampling process (defaults to the first event seen if not specified).
     */
    private final Long referenceTimestamp;
    /**
     * The interval for sampling.
     */
    private final long interval;
    /**
     * The start time of the current sampling interval.
     */
    private Long currentIntervalStart;
    /**
     * Specified interpolations by the user.
     */
    private final List<FieldInterpolation> interpolations;
    /**
     * Used interpolations for all attribute (an attribute defaults {@link LVCFInterpolator} without a specification).
     */
    private FieldInterpolator[] interpolators;
    /**
     * Events based on which the interpolation is computed that happened before or at to the next output timestamp.
     */
    private int requiredHistorySize;
    /**
     * Events based on which the interpolation is computed that happened after the next output timestamp.
     */
    private int requiredFutureSize;
    /**
     * Buffers for the required events to compute the interpolation.
     */
    private Deque<Event> history, future;

    /**
     * Association of an {@link InterpolationMethod} for the name of an attribute in the stream.
     */
    public static class FieldInterpolation {

        /**
         * Interpolation methods for fields.
         */
        public enum InterpolationMethod { LINEAR, LVCF }

        private final String attribute;

        private final InterpolationMethod method;

        public FieldInterpolation(String attribute, InterpolationMethod method) {
            this.attribute = attribute;
            this.method = method;
        }

        public String getAttribute() {
            return attribute;
        }

        public InterpolationMethod getMethod() {
            return method;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            FieldInterpolation that = (FieldInterpolation) o;
            return attribute.equals(that.attribute) && method == that.method;
        }

        @Override
        public int hashCode() {
            return Objects.hash(attribute, method);
        }
    }

    /**
     * Creates a Resampler using the first event start time as a reference timestamp.
     * @param input the input EPA
     * @param interval the interval for sampling
     * @param interpolations the specified interpolations ({@link LVCFInterpolator} if not given)
     */
    public Resampler(EPA input, long interval, FieldInterpolation... interpolations) {
        this(input, interval, Arrays.asList(interpolations));
    }

    /**
     * Creates a Resampler using the first event start time as a reference timestamp.
     * @param input the input EPA
     * @param interval the interval for sampling
     * @param interpolations the specified interpolations ({@link LVCFInterpolator} if not given)
     */
    public Resampler(EPA input, long interval, List<FieldInterpolation> interpolations) {
        this(input, interval, null, interpolations);
    }

    /**
     * Creates a Resampler with the given reference timestamp.
     * @param input the input EPA
     * @param interval the interval for sampling
     * @param referenceTimestamp the reference timestamp from which the sampling is started
     *                           Note: not the first result timestamp which requires a certain number of history events
     * @param interpolations the specified interpolations ({@link LVCFInterpolator} if not given)
     */
    public Resampler(EPA input, long interval, Long referenceTimestamp, FieldInterpolation... interpolations) {
        this(input, interval, referenceTimestamp, Arrays.asList(interpolations));
    }

    /**
     * Creates a Resampler with the given reference timestamp.
     * @param input the input EPA
     * @param interval the interval for sampling
     * @param referenceTimestamp the reference timestamp from which the sampling is started
     *                           Note: not the first result timestamp which requires a certain number of history events
     * @param interpolations the specified interpolations ({@link LVCFInterpolator} if not given)
     */
    public Resampler(EPA input, long interval, Long referenceTimestamp, List<FieldInterpolation> interpolations) {
        super(input);
        this.interval = interval;
        this.referenceTimestamp = referenceTimestamp;
        this.currentIntervalStart = referenceTimestamp;
        this.interpolations = interpolations;
    }

    /**
     * Returns the interval for sampling.
     * @return the interval for sampling
     */
    public long getInterval() {
        return this.interval;
    }

    /**
     * Returns the specified reference timestamp.
     * @return the reference timestamp
     */
    public Optional<Long> getReferenceTimestamp() {
        return Optional.ofNullable(referenceTimestamp);
    }

    /**
     * Returns the specified interpolations.
     * @return the interpolations as defined by the user
     */
    public List<FieldInterpolation> getInterpolations() {
        return this.interpolations;
    }

    @Override
    public EventSchema computeOutputSchema(EventSchema... inputSchemas) throws SchemaException, IncompatibleTypeException {
        return inputSchemas[0];
    }

    @Override
    public EPA replaceInput(int idx, EPA input) {
        if (idx != 0)
            throw new IllegalArgumentException("Invalid input index: " + idx);
        return new Resampler(input, interval, referenceTimestamp, interpolations);
    }

    @Override
    public void initialize(EventChannel... inputStreams) throws EPException {
        final EventSchema inputSchema = inputStreams[0].getSchema();

        interpolators = new FieldInterpolator[inputSchema.getNumAttributes()];
        for (int i = 0; i < interpolators.length; ++i) {
            interpolators[i] = new LVCFInterpolator(i);
        }

        this.interpolations.stream().map(x -> {
            int idx = inputSchema.getAttributeIndex(x.getAttribute());
            Attribute.DataType aType = inputSchema.getAttribute(idx).getType();
            switch ( x.getMethod() ) {
                case LINEAR:
                    return new LinearInterpolator(idx, aType);
                case LVCF:
                    return new LVCFInterpolator(idx);
                default:
                    throw new IllegalArgumentException("Unsupported resampling method: " + x.getMethod() );
            }
        }).forEach(interpolator -> interpolators[interpolator.getFieldIndex()] = interpolator);

        this.requiredHistorySize = 0;
        this.requiredFutureSize = 0;

        for (FieldInterpolator interpolator : interpolators) {
            this.requiredHistorySize = Math.max(requiredHistorySize, interpolator.getRequiredHistorySize());
            this.requiredFutureSize = Math.max(requiredFutureSize, interpolator.getRequiredFutureSize());
        }

        history = new ArrayDeque<>(requiredHistorySize);
        future = new ArrayDeque<>(requiredFutureSize);
    }

    @Override
    public void process(EventChannel input, Event event) {
        final long eventTimestamp = event.getT1();
        if (currentIntervalStart == null) {
            currentIntervalStart = eventTimestamp;
        }
        if (eventTimestamp < currentIntervalStart + interval) {
            appendToHistory(event);
        } else {
            future.add(event);
        }

        flush(eventTimestamp);
    }

    private void appendToHistory(Event e) {
        if (requiredHistorySize > 0) {
            if (history.size() == requiredHistorySize) {
                history.removeFirst();
            }
            history.add(e);
        }
    }

    private void flush(long lastSeen) {
        while (lastSeen >= currentIntervalStart + interval) {
            if (requiredHistorySize <= history.size() && requiredFutureSize <= future.size())
                interpolateTo(currentIntervalStart + interval - 1);
            currentIntervalStart = currentIntervalStart + interval;
            while (!future.isEmpty() && future.getFirst().getT1() < currentIntervalStart + interval)
                appendToHistory(future.removeFirst());
        }
    }

    private void interpolateTo(long timestamp) {
        Object[] payload = new Object[interpolators.length];
        for (int i = 0; i < interpolators.length; ++i) {
            payload[i] = interpolators[i].interpolate(history, future, timestamp);
        }
        publishResult(new SimpleEvent(payload, timestamp));
    }

    @Override
    public void destroy(boolean flush) throws EPException {
        if (flush && currentIntervalStart != null)
            flush(currentIntervalStart + interval);
    }
}
