/*
 * StringValidator.java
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

import java.util.regex.Pattern;

import javax.validation.ConstraintValidatorContext;

import acme.client.components.validation.AbstractValidator;
import acme.client.components.validation.ValidString;
import acme.client.helpers.PropertyHelper;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.HibernateHelper;

public class StringValidator extends AbstractValidator<ValidString, String> {

	// Internal state ---------------------------------------------------------

	private int		min;
	private int		max;
	private String	pattern;

	// Initialiser ------------------------------------------------------------


	@Override
	public void initialise(final ValidString annotation) {
		assert annotation != null;

		this.min = annotation.min();
		this.max = annotation.max();
		this.pattern = annotation.pattern();
	}

	// ConstraintValidator interface ---------------------------............... 

	@Override
	public boolean isValid(final String value, final ConstraintValidatorContext context) {
		// HINT: value can be null
		assert context != null;

		boolean result;
		boolean lengthCondition, patternCondition;
		String key, pattern;

		if (StringHelper.isBlank(value))
			result = true;
		else {
			lengthCondition = this.min <= value.length() && value.length() <= this.max;

			if (!lengthCondition)
				HibernateHelper.replaceParameter(context, "placeholder", "acme.validation.length.message", this.min, this.max);

			if (!lengthCondition || StringHelper.isBlank(this.pattern))
				patternCondition = true;
			else {
				key = String.format("acme.regexes.%s", this.pattern);
				pattern = PropertyHelper.getProperty(key);
				if (StringHelper.isBlank(pattern))
					pattern = this.pattern;

				patternCondition = StringHelper.isBlank(pattern) || Pattern.matches(pattern, value);

				if (!patternCondition)
					HibernateHelper.replaceParameter(context, "placeholder", "acme.validation.pattern.message", pattern);
			}

			result = lengthCondition && patternCondition;
		}

		return result;
	}

}
