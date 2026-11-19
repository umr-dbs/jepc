/**
 * 
 */
package de.umr.jepc.v2.addons.epa;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import de.umr.event.Event;
import de.umr.event.ex.EPException;
import de.umr.event.schema.Attribute.DataType;
import de.umr.event.schema.EventSchema;
import de.umr.event.schema.IncompatibleTypeException;
import de.umr.event.schema.SchemaException;
import de.umr.expressions.definition.Expression;
import de.umr.jepc.v2.addons.epa.extrapolation.Extrapolator;
import de.umr.jepc.v2.addons.epa.extrapolation.FieldExtrapolator;
import de.umr.jepc.v2.addons.epa.extrapolation.impl.LVCFExtrapolator;
import de.umr.jepc.v2.addons.epa.extrapolation.impl.LinearExtrapolator;
import de.umr.jepc.v2.api.bridge.EventChannel;
import de.umr.jepc.v2.api.epa.EPA;
import de.umr.jepc.v2.api.epa.UserDefinedEPA;
import de.umr.jepc.v2.api.epa.pattern.Partition;

/**
 * @author koerberm
 *
 */
public class Extrapolation extends UserDefinedEPA {
	
	public static enum ExtrapolationType { LVCF, LINEAR };
	
	public static class AttributeExtrapolation {
		
		private final String attribute;
		
		private final ExtrapolationType type;

		/**
		 * Creates a new AttributeExtrapolation instance
		 * @param attribute
		 * @param type
		 */
		public AttributeExtrapolation(String attribute, ExtrapolationType type) {
			this.attribute = attribute.toUpperCase();
			this.type = type;
		}

		/**
		 * @return the attribute
		 */
		public String getAttribute() {
			return this.attribute;
		}

		
		/**
		 * @return the type
		 */
		public ExtrapolationType getType() {
			return this.type;
		}

		/**
		 * {@inheritDoc}
		 */
		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((this.attribute == null) ? 0 : this.attribute.hashCode());
			result = prime * result + ((this.type == null) ? 0 : this.type.hashCode());
			return result;
		}

		/**
		 * {@inheritDoc}
		 */
		@Override
		public boolean equals(Object obj) {
			if ( this == obj )
				return true;
			if ( obj == null )
				return false;
			if ( getClass() != obj.getClass() )
				return false;
			AttributeExtrapolation other = (AttributeExtrapolation) obj;
			if ( this.attribute == null ) {
				if ( other.attribute != null )
					return false;
			}
			else if ( !this.attribute.equals(other.attribute) )
				return false;
			if ( this.type != other.type )
				return false;
			return true;
		}
	}
	

	/** The serialVersionUID */
	private static final long serialVersionUID = 1L;
	
	private final long deltaT;

	private final Partition partitionBy;
	
	private final boolean deduplicate;
	
	private final Expression extrapolationCondition;
	
	private final List<AttributeExtrapolation> extrapolationAttributes;
	
	private Extrapolator extrapolator;
	
	private long lastTimestamp = 0L;
	
	public Extrapolation(EPA input, long deltaT, boolean deduplicate, Expression extrapolationCondition, AttributeExtrapolation... def) {
		this( input, deltaT, deduplicate, extrapolationCondition, new Partition(), Arrays.asList(def) );
	}
	
	public Extrapolation(EPA input, long deltaT, boolean deduplicate, Expression extrapolationCondition, List<AttributeExtrapolation> def) {
		this( input, deltaT, deduplicate, extrapolationCondition, new Partition(), def );
	}
	
	public Extrapolation(EPA input, long deltaT, boolean deduplicate, Expression extrapolationCondition, Partition partitionBy, AttributeExtrapolation... def) {
		this( input, deltaT, deduplicate, extrapolationCondition, partitionBy, Arrays.asList(def) );
	}
	
	public Extrapolation(EPA input, long deltaT, boolean deduplicate, Expression extrapolationCondition, Partition partitionBy, List<AttributeExtrapolation> def) {
		super(input);
		this.deltaT = deltaT;
		this.deduplicate = deduplicate;
		this.extrapolationCondition = extrapolationCondition;
		this.partitionBy = partitionBy;
		this.extrapolationAttributes = def;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public EventSchema computeOutputSchema(EventSchema... inputSchemas)
		throws SchemaException, IncompatibleTypeException {
		return inputSchemas[0];
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void initialize(EventChannel... inputStreams) throws EPException {
		final EventSchema schemaIn = inputStreams[0].getSchema();
		
		List<FieldExtrapolator> fes = this.extrapolationAttributes.stream().map( x -> {
			int idx = schemaIn.getAttributeIndex(x.attribute);
			DataType aType = schemaIn.getAttribute(idx).getType();
			switch ( x.type ) {
				case LVCF:
					return new LVCFExtrapolator(idx);
				case LINEAR:
					return new LinearExtrapolator(idx, aType);
				default:
					throw new IllegalArgumentException("Unsupported interpolation type: " + x.type );
			}
		}).collect(Collectors.toList());
		
		this.extrapolator = new Extrapolator(schemaIn, deduplicate, this.extrapolationCondition, partitionBy, fes);
	}
	
	/**
	 * @return the deltaT
	 */
	public long getDeltaT() {
		return this.deltaT;
	}
	
	
	/**
	 * @return the deduplicate
	 */
	public boolean isDeduplicate() {
		return this.deduplicate;
	}

	
	/**
	 * @return the extrapolationCondition
	 */
	public Expression getExtrapolationCondition() {
		return this.extrapolationCondition;
	}

	/**
	 * @return the partitionBy
	 */
	public Partition getPartitionBy() {
		return this.partitionBy;
	}
	
	/**
	 * @return the extrapolationAttributes
	 */
	public List<AttributeExtrapolation> getExtrapolationAttributes() {
		return this.extrapolationAttributes;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void process(EventChannel input, Event event) {
		this.extrapolator.update(event);
		this.lastTimestamp = event.getT1();
		publishResult(event);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void destroy(boolean flush) throws EPException {
		if ( !flush )
			return;
		Iterator<Event> out = this.extrapolator.extrapolateTo(this.lastTimestamp + this.deltaT);
		while ( out.hasNext() ) {
			publishResult(out.next()
				);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Extrapolation replaceInput(int idx, EPA input) {
		if ( idx != 0 )
			throw new IllegalArgumentException("Invalid input index: " + idx);
		return new Extrapolation(input, deltaT, deduplicate, extrapolationCondition, extrapolationAttributes);
	}
}
