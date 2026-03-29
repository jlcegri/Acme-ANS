/*
 * MandatoryValidator.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.validators;

import java.util.Collection;

import javax.validation.ConstraintValidatorContext;

import org.hibernate.internal.util.StringHelper;

import acme.client.components.validation.AbstractValidator;
import acme.client.components.validation.Mandatory;
import acme.client.components.validation.Validator;
import acme.client.helpers.CollectionHelper;
import acme.internals.helpers.ReflectionHelper;

@Validator
public class MandatoryValidator extends AbstractValidator<Mandatory, Object> {

	// Initialiser ------------------------------------------------------------

	@Override
	public void initialise(final Mandatory annotation) {
		assert annotation != null;

		;
	}

	// AbstractValidator interface --------------------------------------------

	@Override
	public boolean isValid(final Object value, final ConstraintValidatorContext context) {
		// HINT: value can be null
		assert context != null;

		boolean result;

		result = value != null;
		if (value != null && value instanceof String)
			result = result && !StringHelper.isBlank((String) value);
		if (value != null && ReflectionHelper.isCollection(value))
			result = result && !((Collection<?>) value).isEmpty() && !CollectionHelper.someNull((Collection<?>) value);

		return result;
	}

}
