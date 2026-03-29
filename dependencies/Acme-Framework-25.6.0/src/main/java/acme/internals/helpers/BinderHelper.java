/*
 * BinderHelper.java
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

import java.util.Map.Entry;
import java.util.Set;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.PropertyValues;
import org.springframework.core.convert.ConversionService;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;

import acme.client.components.models.Dataset;
import acme.client.components.models.Errors;
import acme.client.helpers.SpringHelper;
import acme.client.helpers.StringHelper;
import acme.internals.components.beans.CustomBindingErrorProcessor;
import acme.internals.components.beans.LocalisedBeanPropertyWrapper;
import acme.internals.components.beans.LocalisedDataBinder;

public abstract class BinderHelper {

	// Constructors -----------------------------------------------------------

	protected BinderHelper() {
	}

	// Business methods -------------------------------------------------------

	public static void bind(final Object object, final Dataset dataset, final Errors errors) {
		assert object != null;
		assert dataset != null;
		assert errors != null;

		BindingResult bindingResult;
		Set<String> properties;
		PropertyValues mapping;
		ConversionService conversionService;
		CustomBindingErrorProcessor errorProcessor;
		WebDataBinder binder;
		Dataset camelDataset;

		camelDataset = new Dataset();
		for (final Entry<String, Object> entry : dataset.entrySet()) {
			String property, camelName;
			Object value;

			property = entry.getKey();
			value = entry.getValue();
			if (value instanceof String)
				value = StringHelper.normaliseBlanks((String) value);

			camelName = ReflectionHelper.computeCamelName(property, false);
			camelDataset.put(camelName, value);
		}
		properties = camelDataset.keySet();
		mapping = new MutablePropertyValues(camelDataset);

		conversionService = SpringHelper.getConversionService();
		errorProcessor = new CustomBindingErrorProcessor();

		binder = new LocalisedDataBinder(object);
		binder.setConversionService(conversionService);
		binder.setBindingErrorProcessor(errorProcessor);
		binder.setAllowedFields(properties.toArray(new String[] {}));
		binder.setAutoGrowNestedPaths(true);
		binder.bind(mapping);

		bindingResult = binder.getBindingResult();
		ErrorsHelper.transferErrors(bindingResult, errors);
	}

	public static void unbind(final Object object, final Errors errors, final Dataset source, final Dataset target, final String... properties) {
		assert object != null;
		// HINT: errors can be null.
		// HINT: source can be null.
		assert errors == null || source != null;
		assert target != null;
		assert !StringHelper.someBlank(properties);

		BeanWrapper wrapper;
		Object value;

		wrapper = new LocalisedBeanPropertyWrapper(object);
		wrapper.setAutoGrowNestedPaths(true);
		for (final String property : properties) {
			String camelName;

			camelName = ReflectionHelper.computeCamelName(property, false);
			if (errors != null && errors.hasErrors(property)) {
				assert source.containsKey(camelName) : String.format("Cannot unbind property '%s'", property);
				value = source.get(camelName);
			} else {
				assert wrapper.isReadableProperty(camelName) : String.format("Cannot unbind property '%s'", camelName);
				value = wrapper.getPropertyValue(camelName);
			}
			target.put(camelName, value);
		}
	}

}
