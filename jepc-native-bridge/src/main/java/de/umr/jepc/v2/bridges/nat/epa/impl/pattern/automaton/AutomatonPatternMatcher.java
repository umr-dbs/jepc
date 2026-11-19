package de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton;

import de.umr.event.Event;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.expressions.definition.bindings.Binding;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.translation.TranslatorException;
import de.umr.jepc.v2.api.bridge.EPACallback;
import de.umr.jepc.v2.api.epa.PatternMatcher;
import de.umr.jepc.v2.api.epa.pattern.symbol.Symbol;
import dk.brics.automaton.Automaton;
import dk.brics.automaton.RegExp;
import dk.brics.automaton.State;

import java.util.*;
import java.util.stream.Collectors;

import static de.umr.jepc.v2.api.epa.PatternMatcher.EventSelectionStrategy.*;

//Copy-Pasted most of this from chronicledb-minimal (de.umr.chronicledb.esp.patternMatching.ReplayPatternMatcher)
//TODO: Find a better solution for keeping this logic in both JEPC and ChronicleDB.
public class AutomatonPatternMatcher {

    private final PatternMatcher pm;

    private final Map<Character, EVSymbol> translatedSymbols;

    private final PatternAutomaton automaton;

    private final int numberOfBindings;

    private final OutputMapping outputMapping;

    /** The currently active runs */
    private EPACallback callback;

    // =================================================================================================================

    /**
     * Creates a new pattern matcher for the given pattern definition.
     *
     * @param pm the pattern definition
     */
    public AutomatonPatternMatcher(EventSchema inputSchema, PatternMatcher pm) throws TranslatorException, IncompatibleTypeException {
        this.pm = pm;
        this.translatedSymbols = new HashMap<>();

        List<Binding> previousBindings = new ArrayList<>();
        for (Symbol s : pm.getSymbols()) {
            Bindings tmp = new Bindings(previousBindings.toArray(new Binding[0]));
            EVSymbol evs = EVSymbol.create(s, inputSchema, tmp);

            translatedSymbols.put(evs.getId(), evs);

            for (Binding b : s.getBindings())
                previousBindings.add(b);

        }

        this.numberOfBindings = previousBindings.size();
        this.automaton = translateAutomaton(new RegExp(pm.getPattern().toString()).toAutomaton());
        this.outputMapping = new OutputMapping(pm.getSymbols(), pm.getOutput());
    }

    public de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton.AutomatonState createEmptyState() {
        return new de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton.AutomatonState();
    }

    // =================================================================================================================

    /**
     * Translates the given automaton into a buffered automaton.
     *
     * @param automaton the automaton the translated
     * @return the buffered automaton implementation
     */
    private PatternAutomaton translateAutomaton(Automaton automaton) {
        Map<State, AutomatonState> stateMap = new HashMap<>();
        Set<State> states = automaton.getStates();
        State initState = automaton.getInitialState();

        {
            int id = 0;
            for (State s : states) {
                stateMap.put(s, new AutomatonState(id++, s.isAccept()));
            }
        }

        for ( var kv : stateMap.entrySet() ) {
            // Add state to map, if not already contained
            for (dk.brics.automaton.Transition transition : kv.getKey().getTransitions()) {
                AutomatonTransition.Type type = (kv.getKey() == transition.getDest()) ? AutomatonTransition.Type.TAKE : AutomatonTransition.Type.PROCEED;
                stateMap.get(kv.getKey()).addTransition(
                        new AutomatonTransition(
                            stateMap.get(transition.getDest()).id,
                            translatedSymbols.get(transition.getMax()),
                            type));
            }
        }

        // Sorted states
        List<AutomatonState> sortedStates = stateMap.values().stream().sorted(Comparator.comparingInt(AutomatonState::getId)).collect(Collectors.toList());

        return new PatternAutomaton(sortedStates, stateMap.get(initState), numberOfBindings);
    }

    /**
     * The actual matching process
     * @param event
     */
    public void match(de.umr.jepc.v2.bridges.nat.epa.impl.pattern.automaton.AutomatonState state, Event event) {

        for ( var ri = state.iterateMatches(); ri.hasNext(); ) {
            PartialMatch match = ri.next();
            AutomatonState bs = automaton.states.get(match.getCurrentState());

            // Timeout
            if ( event.getT1() - match.getFirstTimestamp() >= pm.getWithin() ) {
                ri.remove();
                continue;
            }


            // Check transitions
            if ( pm.getEventSelectionStrategy() == SKIP_TILL_ANY_MATCH ) {
                for ( AutomatonTransition t : bs.transitions ) {
                    if ( t.symbol.getCondition().eval(match.getEvents(),event,match.getVariables()) ) {
                        var clone = match.copy();
                        t.symbol.updateBindings(clone.getEvents(),event,clone.getVariables());
                        clone.getEvents().add(event);
                        // Result ?
                        if ( automaton.states.get(t.target).isAccept() ) {
                            callback.receive(outputMapping.create(match.getVariables(),event.getT1(),match.getStartingSystemTime(), match.getEndingSystemTime()));
                        }
                        // Add clone
                        else {
                            clone.setCurrentState(t.target);
                            ri.add(clone);
                        }
                        break;
                    }
                }
            }
            else {
                boolean found = false;
                for ( AutomatonTransition t : bs.transitions ) {
                    if ( t.symbol.getCondition().eval(match.getEvents(),event,match.getVariables()) ) {
                        t.symbol.updateBindings(match.getEvents(),event,match.getVariables());
                        match.getEvents().add(event);
                        match.setCurrentState(t.target);
                        found = true;
                        break;
                    }
                }
                // Result?
                if ( automaton.states.get(match.getCurrentState()).isAccept() ) {
                    callback.receive(outputMapping.create(match.getVariables(),event.getT1(),match.getStartingSystemTime(), match.getEndingSystemTime()));
                    ri.remove();
                }
                // Strict pruning
                else if ( !found && pm.getEventSelectionStrategy() == STRICT_CONTIGUITY ) {
                    ri.remove();
                }
            }
        }

        // Start new run
        automaton.tryStartRun(event).ifPresent(state::addMatch);
    }

    public void setCallback(EPACallback callback) {
        this.callback = callback;
    }

    // ============================================================================

    /**
     * Represents a transition in the automaton.
     */
    private static class AutomatonTransition implements Comparable<AutomatonTransition> {

        enum Type {PROCEED, TAKE}

        final int target;
        final EVSymbol symbol;
        final Type type;

        AutomatonTransition(int targetState, EVSymbol symbol, Type type) {
            this.target = targetState;
            this.symbol = symbol;
            this.type = type;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        public int compareTo(AutomatonTransition o) {
            return type.compareTo(o.type);
        }
    }

    // ============================================================================

    /**
     * Represents a state in the automaton
     */
    private static class AutomatonState {

        private final int id;

        /**
         * Contains all transitions from this state
         */
        private final List<AutomatonTransition> transitions;

        /**
         * Indicates if this state is accepting
         */
        private final boolean accept;

        /**
         * Creates a new buffer state.
         * @param accept  flag indicating whether this state is an accepting state
         */
        public AutomatonState(int id, boolean accept) {
            this.id = id;
            this.transitions = new ArrayList<>();
            this.accept = accept;
        }

        public int getId() {
            return id;
        }

        /**
         * Returns if this state is an accepting state.
         *
         * @return <tt>true</tt> if this state is accepting, <tt>false</tt> otherwise
         */
        public boolean isAccept() {
            return accept;
        }

        /**
         * Adds an outgoing transition to this state.
         *
         * @param transition the new transition
         */
        protected void addTransition(AutomatonTransition transition) {
            transitions.add(transition);
            Collections.sort(transitions);
        }
    }

    // ============================================================================

    /**
     * Represents an automaton accepting the runs expressed by a pattern
     */
    private static class PatternAutomaton {
        final List<AutomatonState> states;
        final AutomatonState initialState;
        final int variableCount;

        public PatternAutomaton(List<AutomatonState> states, AutomatonState initialState, int variableCount) {
            this.states = states;
            this.initialState = initialState;
            this.variableCount = variableCount;
        }

        public Optional<PartialMatch> tryStartRun(Event e){
            for (AutomatonTransition t : initialState.transitions) {
                if (t.symbol.getCondition().eval(e)) {
                    PartialMatch pm = new PartialMatch(t.target, variableCount);
                    t.symbol.updateBindings(e,pm.getVariables());
                    pm.getEvents().add(e);
                    return Optional.of(pm);
                }
            }
            return Optional.empty();
        }
    }
}
