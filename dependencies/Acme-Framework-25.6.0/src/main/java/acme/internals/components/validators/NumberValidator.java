/*
 * NumberValidator.java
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

import javax.validation.ConstraintValidatorContext;

import acme.client.components.validation.AbstractValidator;
import acme.client.components.validation.ValidNumber;
import acme.client.helpers.MathHelper;
import acme.internals.helpers.HibernateHelper;

public class NumberValidator extends AbstractValidator<ValidNumber, Number> {

	// Internal state ---------------------------------------------------------

	private double	minimum;
	private double	maximum;
	private int		integer;
	private int		fraction;

	// Initialiser ------------------------------------------------------------


	@Override
	public void initialise(final ValidNumber annotation) {
		assert annotation != null;

		this.minimum = annotation.min();
		this.maximum = annotation.max();
		this.integer = annotation.integer();
		this.fraction = annotation.fraction();
	}

	// AbstractValidator interface -------------------------------------------- 

	@Override
	public boolean isValid(final Number value, final ConstraintValidatorContext context) {
		// HINT: value can be null
		assert context != null;

		boolean result;
		double doubleValue;
		int[] digits;

		if (value == null)
			result = true;
		else {
			doubleValue = value.doubleValue();
			result = this.minimum <= doubleValue && doubleValue <= this.maximum;

			if (!result)
				HibernateHelper.replaceParameter(context, "placeholder", "acme.validation.range.message", this.minimum, this.maximum);
			else {
				digits = MathHelper.computeDigits(doubleValue);
				result = digits[0] <= this.integer && digits[1] <= this.fraction;
				if (!result)
					HibernateHelper.replaceParameter(context, "placeholder", "acme.validation.digits.message", this.integer, this.fraction);
			}
		}

		return result;
	}

}
