package de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates.expavg;


import de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates.AggregateFunction;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Exponential Moving Average (EMA) with smoothing factor "alpha"
 * new_EMA = alpha* newEvent  +  (1-alpha)* old_EMA
 * using Lists
 * */

public class ExpAverageListFunction implements AggregateFunction<List<Double>, Double, Number> {

    private static final long serialVersionUID = 1L;

    /* smoothing factor */
    private final double alpha;

    public ExpAverageListFunction(double alpha){
        this.alpha = alpha;
    }


    @Override
    public List<Double> fInit() {
        return null;
    }

    @Override
    public List<Double> fInit(Number initialValue) {
        List<Double> l = new ArrayList();
        l.add(initialValue.doubleValue());
        return l;
    }

    @Override
    public List<Double> fMerge(List<Double> left, List<Double> right) {
        if(left==null)
            return right;
        List<Double> l = new ArrayList(left);
        l.addAll(right);
        return l;
    }

    @Override
    public Double fEval(List<Double> value, long counter) {
        double result = 0;
        if(value.size()>0){
            result=value.get(0);
        }
        if(value.size()>1)
            for (int i = 1; i < value.size(); i++) {
                result = ((1-alpha)*result) + (alpha*value.get(i));
            }
        return result;
    }
}
