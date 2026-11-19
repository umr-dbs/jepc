package de.umr.jepc.v2.bridges.nat.epa.impl.correlator;

import de.umr.event.Event;

import java.util.*;

/**
 * An index for events based on value of type E and the time interval of events.
 * Allows efficient access to events matching a given value with secondary ordering of timestamps through a TreeMap.
 * Also allows efficient pruning of events based on the end timestamp through a Heap on end-timestamps.
 * @param <E> type of the indexed value
 */
class TemporalEventIndex<E> {

    /**
     * Holds all events ordered by the event variable.
     */
    private final NavigableMap<EventVariable<E>, Event> sortedAttributeMap;

    /**
     * Holds all elements ordered by their end-timestamp for efficient cleanup.
     */
    private final PriorityQueue<EventVariable> endOrderQueue = new PriorityQueue<>(
            Comparator.comparing(EventVariable::getEndTime)
    );

    /**
     * Internal unique id for events.
     */
    private long internalId = 0;

    private final EventVariable dummyTimeStampLower = new EventVariable(Long.MAX_VALUE,
            Long.MIN_VALUE, 0, null);
    private final EventVariable dummyTimeStampUpper = new EventVariable(Long.MIN_VALUE,
            0, Long.MIN_VALUE, null);


    public TemporalEventIndex(Comparator<E> comparator) {
        this.sortedAttributeMap = new TreeMap<>(new EventVariableComparator<>(comparator));
    }


    /**
     * Adds the given event to this index
     *
     * @param event the event to add
     */
    public void add(E variable, Event event) {
        EventVariable<E> timeStamp = new EventVariable<>(internalId++, event.getT1(), event.getT2(), variable);
        sortedAttributeMap.put(timeStamp, event);
        endOrderQueue.add(timeStamp);
    }

    /**
     * @return the size of this index
     */
    public int size() {
        return sortedAttributeMap.size();
    }

    /**
     * clears this index
     */
    public void clear() {
        sortedAttributeMap.clear();
        endOrderQueue.clear();
    }

    /**
     * Removes all events with timestamps &lt;= the given one
     *
     * @param timestamp the upper bound of timestamps to remove (inclusive)
     */
    public void removeWithEndTimeStampLQ(long timestamp) {
        while (!endOrderQueue.isEmpty() && endOrderQueue.peek().getEndTime() <= timestamp) {
            sortedAttributeMap.remove(endOrderQueue.poll());
        }
    }

    /**
     * Creates an iterator with all events having the same variable within the given time interval,
     *
     * @param variable the variable to search for
     * @param startTime the start time of the search interval
     * @param endTime the end time of the search interval
     * @return an iterator which elements fulfill the search condition
     */
    public Iterator<Event> getMatchingEvents(E variable, long startTime, long endTime) {
        //Set lower bound
        dummyTimeStampLower.setEndTime(startTime);
        dummyTimeStampLower.setVariable(variable);
        //Set upper bound
        dummyTimeStampUpper.setStartTime(endTime);
        dummyTimeStampUpper.setVariable(variable);

        return sortedAttributeMap.subMap(dummyTimeStampLower, false, dummyTimeStampUpper, false)
                .values()
                .iterator();
    }

    /**
     * @{inheritDoc
     */
    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append(String.format("EventVariableIndex: [%n"));
        for (Event oa : sortedAttributeMap.values()) {
            result.append(String.format("  %s%n", oa));
        }
        result.append("]");
        return result.toString();
    }

    private static final class EventVariable<E> {
        private final long id;
        private long startTime;
        private long endTime;
        private E variable;

        public EventVariable(long id, long startTime, long endTime, E variable) {
            this.id = id;
            this.startTime = startTime;
            this.endTime = endTime;
            this.variable = variable;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public void setVariable(E variable) {
            this.variable = variable;
        }

    }

    private static final class EventVariableComparator<E> implements Comparator<EventVariable<E>> {

        private final Comparator<E> variableComparator;

        private EventVariableComparator(Comparator<E> variableComparator) {
            this.variableComparator = variableComparator;
        }

        @Override
        public int compare(EventVariable<E> o1, EventVariable<E> o2) {
            int variableComparison = variableComparator.compare(o1.variable, o2.variable);
            if (variableComparison == 0) {
                int startTimeComparison = Long.compare(o1.startTime, o2.startTime);
                if (startTimeComparison == 0) {
                    int endTimeComparison = Long.compare(o1.endTime, o2.endTime);
                    if (endTimeComparison == 0) {
                        return Long.compare(o1.id, o2.id);
                    }
                    return endTimeComparison;
                }
                return startTimeComparison;
            }
            return variableComparison;
        }
    }

}
