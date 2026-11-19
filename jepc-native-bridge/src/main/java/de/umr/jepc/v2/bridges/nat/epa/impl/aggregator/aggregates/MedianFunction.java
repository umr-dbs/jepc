package de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates;

import de.umr.jepc.v2.api.util.Triple;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * MedianAggregateFunction
 *
 * @author Christian Koch
 *
 */
public class MedianFunction implements AggregateFunction<List<Double>, Double, Number> {


    /** The serialVersionUID */
	private static final long serialVersionUID = 1L;

	@Override
    public List<Double> fInit() {
        return null;
    }

    @Override
    public List<Double> fInit(Number initialValue) {
        return new ArrayList(Arrays.asList(initialValue.doubleValue()));
    }

    @Override
    public List<Double> fMerge(List<Double> left, List<Double> right) {
        if(left == null)
            return right;
        List<Double> result = new ArrayList<>();
        int l = 0;
        int r = 0;
        while(left.size()>l && right.size()>r){
            if(left.get(l)<=right.get(r)){
                result.add(left.get(l++));
            }else{
                result.add(right.get(r++));
            }
        }
        while(left.size()>l)
            result.add(left.get(l++));
        while(right.size()>r)
            result.add(right.get(r++));
        return result;
    }

    @Override
    public Double fEval(List<Double> value, long counter) {
        double median, floor, ceil;
        int n = value.size();
        if(n % 2 == 0) { //even number of observations, use mean of two middle values (floor, ceil)
            floor = value.get((n/2)-1);
            ceil = value.get(n/2);
            median = 0.5* (floor + ceil);
        } else {
            median = floor = ceil = value.get(((n+1)/2)-1);
        }
        return median;
    }
}
