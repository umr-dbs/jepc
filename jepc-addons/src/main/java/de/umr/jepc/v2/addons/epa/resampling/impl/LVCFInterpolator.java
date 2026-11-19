package de.umr.jepc.v2.addons.epa.resampling.impl;

import de.umr.event.Event;
import de.umr.jepc.v2.addons.epa.resampling.FieldInterpolator;

import java.util.Deque;

public class LVCFInterpolator implements FieldInterpolator {
    private final int fieldIndex;

    public LVCFInterpolator(int fieldIndex) {
        this.fieldIndex = fieldIndex;
    }

    @Override
    public int getFieldIndex() {
        return fieldIndex;
    }

    @Override
    public int getRequiredHistorySize() {
        return 1;
    }

    @Override
    public int getRequiredFutureSize() {
        return 0;
    }

    @Override
    public Object interpolate(Deque<Event> history, Deque<Event> future, long timestamp) {
        return history.getLast().get(fieldIndex);
    }
}
