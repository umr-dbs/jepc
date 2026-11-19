package de.umr.jepc.v2.api.epa.aggregates;

import de.umr.jepc.v2.api.epa.window.Window;

/**
 * Calculates the Exponential Moving Average (EMA) Indikator value on the given attribute for
 * all valid events. Validity is determined by the applied
 * {@link Window}-EPA.
 * <br>
 * This aggregate only applied to numeric attribtues.
 *
 */
public class ExpAvg extends Aggregate {

    private static final long serialVersionUID = 1L;

    private double alpha = 0.5; // smoothing factor

    /**
     * @param attributeIn The attribute to calculate the average on
     * @param attributeOut The name of the output attribute
     */
    public ExpAvg(String attributeIn, String attributeOut) {
        super(attributeIn, attributeOut);
    }

    /**
     * @param attributeIn The attribute to calculate the average on
     * @param alpha smoothing factor between 0 an 1; default 0.5
     * @param attributeOut The name of the output attribute
     */
    public ExpAvg(String attributeIn, double alpha, String attributeOut) {
        super(attributeIn, attributeOut);
        if (alpha > 0 && alpha <1)
            this.alpha=alpha;
    }

    /**
     * smoothing factor
     * */
    public double getAlpha() {
        return alpha;
    }


}
