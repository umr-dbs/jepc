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
package de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates.sum;

import de.umr.jepc.v2.bridges.nat.epa.impl.aggregator.aggregates.AggregateFunction;

/**
 * Partial aggregate for sum computations on double-values.
 * 
 * @author Michael Körber
 *
 */
public class DoubleSumFunction implements AggregateFunction<Double, Double, Number> {

  private static final long serialVersionUID = 1L;
	
  /**
   * @{inheritDoc
   */
  @Override
  public Double fInit() {
    return 0.0;
  }

  /**
   * @{inheritDoc
   */
  @Override
  public Double fMerge(Double left, Double right) {
    return left + right;
  }

  /**
   * @{inheritDoc
   */
  @Override
  public Double fEval(Double value, long counter) {
    return value;
  }

  /**
   * @{inheritDoc
   */
  @Override
  public Double fInit(Number initialValue) {
    return initialValue.doubleValue();
  }

}
