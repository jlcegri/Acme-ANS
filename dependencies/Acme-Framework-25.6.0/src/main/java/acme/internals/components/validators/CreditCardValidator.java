/*
 * CreditCardValidator.java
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
import acme.client.components.validation.ValidCreditCard;
import acme.client.components.validation.Validator;
import acme.client.helpers.MathHelper;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.HibernateHelper;

@Validator
public class CreditCardValidator extends AbstractValidator<ValidCreditCard, String> {

	// Initialiser ------------------------------------------------------------

	@Override
	public void initialise(final ValidCreditCard annotation) {
		assert annotation != null;

		;
	}

	// AbstractValidator interface --------------------------------------------

	@Override
	public boolean isValid(final String value, final ConstraintValidatorContext context) {
		// HINT: value can be null
		assert context != null;

		boolean result;
		boolean formatCondition, luhnCondition;
		String number;

		if (StringHelper.isBlank(value))
			result = true;
		else {
			formatCondition = StringHelper.matches(value, "^\\s*\\d(?:\\d\\s*(-\\s*)?)+\\d\\s*$");

			number = value.replaceAll("[^\\d]", "");
			assert !formatCondition || number.length() >= 2;
			luhnCondition = !formatCondition || MathHelper.checkLuhn(number);

			result = formatCondition && luhnCondition;

			if (!result)
				HibernateHelper.replaceParameter(context, "placeholder", "org.hibernate.validator.constraints.CreditCardNumber.message");
		}

		return result;
	}

}
