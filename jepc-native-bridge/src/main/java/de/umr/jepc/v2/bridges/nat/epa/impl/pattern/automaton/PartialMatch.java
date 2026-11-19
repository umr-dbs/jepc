package de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton;

import de.umr.event.Event;
import de.umr.expressions.translation.bindings.BoundVariables;

import java.util.ArrayList;
import java.util.List;

public class PartialMatch {

    private int currentState;
    private final List<Event> events;
    private final BoundVariables variables;

    public PartialMatch(int currentState, int variableCount) {
        this.currentState = currentState;
        this.events = new ArrayList<>();
        this.variables = new BoundVariables(variableCount);
    }

    private PartialMatch(PartialMatch toCopy) {
        this.currentState = toCopy.currentState;;
        this.events = new ArrayList<>(toCopy.events);
        this.variables = toCopy.variables.copy();
    }


    public PartialMatch copy() {
        return new PartialMatch(this);
    }

    public List<Event> getEvents() {
        return events;
    }

    public int getCurrentState() {
        return currentState;
    }

    public void setCurrentState(int currentState) {
        this.currentState = currentState;
    }

    public BoundVariables getVariables() {
        return variables;
    }

    public long getFirstTimestamp() {
        return events.get(0).getT1();
    }

    public long getStartingSystemTime(){
        return events.get(0).getStartingSystemTime();
    }

    public long getEndingSystemTime(){
        return events.get(events.size()-1).getEndingSystemTime();
    }

    @Override
    public String toString() {
        return "PartialMatch{" +
                "events=" + events +
                '}';
    }
}
