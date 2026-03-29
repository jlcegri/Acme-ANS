/*
 * JacksonBeanSerialiser.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.beans;

import java.io.IOException;

import org.springframework.core.convert.ConversionService;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

public class JacksonBeanSerialiser<T> extends JsonSerializer<T> {

	// Internal state ---------------------------------------------------------

	private final ConversionService conversionService;

	// Constructors -----------------------------------------------------------


	public JacksonBeanSerialiser(final ConversionService conversionService) {
		assert conversionService != null;

		this.conversionService = conversionService;
	}

	// JsonSerializer interface -----------------------------------------------

	@Override
	public void serialize(final T value, final JsonGenerator generator, final SerializerProvider provider) throws IOException {
		// HINT: value can be null
		assert generator != null;
		assert provider != null;

		Object serialisation;

		if (value == null)
			generator.writeObject(null);
		else {
			if (this.conversionService.canConvert(value.getClass(), String.class))
				serialisation = this.conversionService.convert(value, String.class);
			else
				serialisation = value.toString();
			generator.writeObject(serialisation);
		}
	}
}
