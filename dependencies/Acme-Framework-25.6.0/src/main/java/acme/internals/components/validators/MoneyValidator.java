/*
 * MoneyValidator.java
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

import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;

import acme.client.components.datatypes.Money;
import acme.client.components.validation.AbstractValidator;
import acme.client.components.validation.ValidMoney;
import acme.client.components.validation.Validator;
import acme.client.helpers.PropertyHelper;
import acme.internals.helpers.HibernateHelper;

@Validator
public class MoneyValidator extends AbstractValidator<ValidMoney, Money> {

	// Internal state ---------------------------------------------------------

	private double	lowerLimit;
	private double	upperLimit;

	// Initialiser ------------------------------------------------------------


	@Override
	public void initialise(final ValidMoney annotation) {
		assert annotation != null;

		this.lowerLimit = annotation.min();
		if (Double.isNaN(this.lowerLimit))
			this.lowerLimit = PropertyHelper.getRequiredProperty("acme.data.money.minimum", double.class);

		this.upperLimit = annotation.max();
		if (Double.isNaN(this.upperLimit))
			this.upperLimit = PropertyHelper.getRequiredProperty("acme.data.money.maximum", double.class);
	}

	// AbstractValidator interface --------------------------------------------

	@Override
	public boolean isValid(final Money value, final ConstraintValidatorContext context) {
		// HINT: value can be null
		assert context != null;

		boolean result;
		HibernateConstraintValidatorContext hibernateContext;

		hibernateContext = context.unwrap(HibernateConstraintValidatorContext.class);

		if (value == null)
			result = true;
		else {
			result = this.lowerLimit <= value.getAmount() && value.getAmount() <= this.upperLimit;

			if (!result)
				HibernateHelper.replaceParameter(hibernateContext, "placeholder", "acme.validation.range.message", this.lowerLimit, this.upperLimit);
		}

		return result;
	}

}
