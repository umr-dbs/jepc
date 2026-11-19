package de.umr.jepc.v2.addons.epa.resampling;

import de.umr.event.Event;

import java.util.Deque;

public interface FieldInterpolator {
    int getFieldIndex();

    int getRequiredHistorySize();

    int getRequiredFutureSize();

    Object interpolate(Deque<Event> history, Deque<Event> future, long timestamp);
}
