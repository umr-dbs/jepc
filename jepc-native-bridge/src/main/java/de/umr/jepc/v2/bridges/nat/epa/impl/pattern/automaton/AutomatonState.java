package de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton;

import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

public class AutomatonState {

    private final List<PartialMatch> matches = new LinkedList<>();

    public ListIterator<PartialMatch> iterateMatches() {
        return matches.listIterator();
    }

    public void addMatch(PartialMatch m) {
        matches.add(m);
    }

}
