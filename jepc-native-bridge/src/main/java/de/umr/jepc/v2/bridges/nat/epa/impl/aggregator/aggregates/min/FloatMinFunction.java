/*
 * Copyright (c) 2012, 2013, 2014
 * Database Research Group, University of Marburg.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates.min;

import de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates.AggregateFunction;

/**
 * Partial aggregate for minimum computations on float-values.
 * 
 * @author Michael Körber
 *
 */
public class FloatMinFunction implements AggregateFunction<Float, Float, Float> {

  private static final long serialVersionUID = 1L;
	
  /**
   * @{inheritDoc
   */
  @Override
  public Float fInit() {
    return Float.POSITIVE_INFINITY;
  }

  /**
   * @{inheritDoc
   */
  @Override
  public Float fMerge(Float left, Float right) {
    return right < left ? right : left;
  }

  /**
   * @{inheritDoc
   */
  @Override
  public Float fEval(Float value, long counter) {
    return value;
  }

  /**
   * @{inheritDoc
   */
  @Override
  public Float fInit(Float initialValue) {
    return initialValue;
  }

}
