package de.umr.jepc.v2.bridges.nat.epa.impl.correlator;

import de.umr.event.Event;
import de.umr.event.impl.CompoundEvent;
import de.umr.event.schema.Attribute;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.expressions.definition.Expression;
import de.umr.expressions.definition.atomic.Variable;
import de.umr.expressions.definition.bindings.Bindings;
import de.umr.expressions.definition.predicate.Equal;
import de.umr.expressions.translation.EvaluableExpression;
import de.umr.expressions.translation.ExpressionTranslator;
import de.umr.expressions.translation.TranslatorException;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.Correlator;
import de.umr.jepc.v2.bridges.nat.epa.util.IllegalConditionException;

import java.util.Comparator;
import java.util.Iterator;
import java.util.Optional;

/**
 * Implementation of a native binary join over data streams for JEPC.
 * Joins are evaluated on the join condition first.
 * Currently only supports equi-join conditions directly on an event attribute.
 */
public class NativeAttributeCorrelator<E> extends NativeCorrelator {

    private final TemporalEventIndex<E> statusLeft;
    private final TemporalEventIndex<E> statusRight;

    /**
     * Extracts the attribute from an event the left input stream.
     */
    private final EvaluableExpression<? extends E> variableExtractorLeft;
    /**
     * Extracts the attribute from an event in the right input stream.
     */
    private final EvaluableExpression<? extends E> variableExtractorRight;

    public NativeAttributeCorrelator(Correlator def, EventChannel left, EventChannel right) throws IllegalConditionException, TranslatorException, IncompatibleTypeException, SchemaException {
        super(def, left, right);
        Expression condition = def.getCondition();
        if(!conditionHasValidForm(condition))
            throw new IllegalConditionException("Join condition is not an equi-join condition");
        Variable firstVariable = (Variable) condition.getInput(0);
        Variable secondVariable = (Variable) condition.getInput(1);

        EventSchema leftStreamSchema = left.getSchema().copy();
        if(def.getLeftAlias() != null)
            leftStreamSchema.setQualifier(def.getLeftAlias());
        EventSchema rightStreamSchema = right.getSchema().copy();
        if(def.getRightAlias() != null)
            rightStreamSchema.setQualifier(def.getRightAlias());

        Variable leftVariable = findMatchingVariable(leftStreamSchema, firstVariable, secondVariable)
                .orElseThrow(() -> new IllegalConditionException("Join condition does not contain left stream"));
        Variable remainingVariable = leftVariable == firstVariable ? secondVariable : firstVariable;
        Variable rightVariable = findMatchingVariable(rightStreamSchema, remainingVariable)
                .orElseThrow(() -> new IllegalConditionException("Join condition does not contain right stream"));

        Attribute.DataType leftDataType = leftVariable.getDataType(leftStreamSchema, new Bindings());
        Attribute.DataType rightDataType = rightVariable.getDataType(rightStreamSchema, new Bindings());
        Attribute.DataType gct = Attribute.DataType.getGCT(leftDataType, rightDataType);

        Class<E> clazz = computeClass(gct);
        Comparator<E> comparator = getComparator(gct);

        this.variableExtractorLeft = ExpressionTranslator.INSTANCE.translate(leftVariable, clazz, leftStreamSchema, new Bindings());
        this.variableExtractorRight = ExpressionTranslator.INSTANCE.translate(rightVariable, clazz, rightStreamSchema, new Bindings());

        this.statusLeft = new TemporalEventIndex(comparator);
        this.statusRight = new TemporalEventIndex(comparator);
    }

    private static boolean conditionHasValidForm(Expression condition){
        boolean result = true;
        result &= condition instanceof Equal;
        result &= condition.getArity() >= 1 && condition.getInput(0) instanceof Variable;
        result &= condition.getArity() >= 2 && condition.getInput(1) instanceof Variable;
        result &= condition.getArity() == 2;
        return result;
    }

    private static Optional<Variable> findMatchingVariable(EventSchema eventSchema, Variable firstVariable, Variable secondVariable){
        if(eventSchema.containsAttribute(firstVariable.getName()))
            return Optional.of(firstVariable);
        if(eventSchema.containsAttribute(secondVariable.getName()))
            return Optional.of(secondVariable);
        return Optional.empty();
    }

    private static Optional<Variable> findMatchingVariable(EventSchema eventSchema, Variable variable){
        if(eventSchema.containsAttribute(variable.getName()))
            return Optional.of(variable);
        return Optional.empty();
    }

    private static Class computeClass(Attribute.DataType dataType) throws IllegalConditionException {
        switch (dataType) {
            case BOOLEAN:
                return Boolean.class;
            case BYTE:
            case SHORT:
            case INTEGER:
            case LONG:
            case FLOAT:
            case DOUBLE:
                return Number.class;
            case STRING:
                return String.class;
        }
        throw new IllegalConditionException("Join condition is on unsupported data type: " + dataType);
    }

    private static Comparator getComparator(Attribute.DataType dataType){
        if ( dataType == Attribute.DataType.BOOLEAN ) {
            return Comparator.comparing(Boolean::getBoolean);
        }
        else if (dataType.isNumeric()) {
            switch ( dataType ) {
                case BYTE:
                case SHORT:
                case INTEGER: return Comparator.comparingInt(Number::intValue);
                case LONG: return Comparator.comparingLong(Number::longValue);
                case FLOAT: return Comparator.comparing(Number::floatValue);
                case DOUBLE: return Comparator.comparingDouble(Number::doubleValue);
                default:
            }
        } else if (dataType == Attribute.DataType.STRING) {
            return (Comparator<String>) String::compareTo;
        }
        throw new IncompatibleTypeException("No implementation for Comparator with input-type: " + dataType);
    }


    @Override
    protected void processLeft(Event event) {
        E variable = variableExtractorLeft.eval(event);
        statusLeft.add(variable, event);

        CompoundEvent access = new CompoundEvent();
        access.setE1(event);

        statusRight.removeWithEndTimeStampLQ(event.getT1());

        Iterator<Event> iterator = statusRight.getMatchingEvents(variable, event.getT1(), event.getT2());
        while (iterator.hasNext()) {
            access.setE2(iterator.next());
            out.add(access.materialize());
        }
    }

    @Override
    protected void processRight(Event event) {
        E variable = variableExtractorRight.eval(event);
        statusRight.add(variable, event);

        CompoundEvent access = new CompoundEvent();
        access.setE2(event);

        statusLeft.removeWithEndTimeStampLQ(event.getT1());

        Iterator<Event> iterator = statusLeft.getMatchingEvents(variable, event.getT1(), event.getT2());
        while (iterator.hasNext()) {
            access.setE1(iterator.next());
            out.add(access.materialize());
        }
    }

}
