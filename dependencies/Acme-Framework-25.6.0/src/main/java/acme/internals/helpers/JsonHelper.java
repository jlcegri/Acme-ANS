/*
 * JsonHelper.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.helpers;

import java.util.Date;
import java.util.Map;

import org.hibernate.internal.util.StringHelper;
import org.springframework.core.convert.ConversionService;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import acme.client.components.basis.AbstractDatatype;
import acme.client.components.datatypes.Money;
import acme.client.helpers.SpringHelper;
import acme.internals.components.beans.JacksonBeanSerialiser;
import acme.internals.components.exceptions.PassThroughException;
import acme.internals.helpers.SerialisationHelper.Format;

public abstract class JsonHelper {

	// Constructors -----------------------------------------------------------

	protected JsonHelper() {
	}

	// Business methods -------------------------------------------------------

	public static Object convert(final Object source) {
		// HINT: source can be null

		Object result;

		{
			ConversionService conversionService;
			ObjectMapper objectMapper;
			SimpleModule module;

			conversionService = SpringHelper.getConversionService();

			module = new SimpleModule();
			module.addSerializer(Date.class, new JacksonBeanSerialiser<>(conversionService));
			module.addSerializer(Money.class, new JacksonBeanSerialiser<>(conversionService));
			module.addSerializer(Double.class, new JacksonBeanSerialiser<>(conversionService));
			module.addSerializer(AbstractDatatype.class, new JacksonBeanSerialiser<>(conversionService));

			objectMapper = new ObjectMapper();
			objectMapper.registerModule(module);

			try {
				result = objectMapper.writeValueAsString(source);
			} catch (JsonProcessingException auch) {
				throw new PassThroughException(auch);
			}
		}

		return result;
	}

	@SuppressWarnings("unchecked")
	public static String toQueryString(final String text) {
		assert !StringHelper.isBlank(text);

		String result;
		Map<String, Object> map;
		UriComponentsBuilder builder;

		map = SerialisationHelper.read(Format.JSON, text, Map.class);
		builder = UriComponentsBuilder.newInstance();
		map.forEach((key, value) -> JsonHelper.addQueryParam(builder, key, value));
		result = builder.build().encode().toUriString();
		result = result.startsWith("?") ? result.substring(1) : result;

		return result;
	}

	// Ancillary methods ------------------------------------------------------

	private static void addQueryParam(final UriComponentsBuilder builder, final String key, final Object value) {
		assert builder != null;
		assert !StringHelper.isBlank(key);
		// HINT: value can be null

		if (value instanceof Map)
			((Map<?, ?>) value).forEach((subKey, subValue) -> JsonHelper.addQueryParam(builder, key + "." + subKey, subValue));
		else if (value instanceof Iterable) {
			int index = 0;
			for (Object item : (Iterable<?>) value) {
				JsonHelper.addQueryParam(builder, key + "[" + index + "]", item);
				index++;
			}
		} else
			builder.queryParam(key, value);
	}

}
