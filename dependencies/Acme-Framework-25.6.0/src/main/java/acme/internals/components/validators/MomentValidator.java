/*
 * MomentValidator.java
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

import java.util.Date;

import javax.validation.ConstraintValidatorContext;

import acme.client.components.validation.AbstractValidator;
import acme.client.components.validation.ValidMoment;
import acme.client.components.validation.Validator;
import acme.client.helpers.ConversionHelper;
import acme.client.helpers.MomentHelper;
import acme.client.helpers.PropertyHelper;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.HibernateHelper;

@Validator
public class MomentValidator extends AbstractValidator<ValidMoment, Date> {

	// Internal state ---------------------------------------------------------

	private boolean	past;
	private Date	lowerLimit;
	private Date	upperLimit;

	// Initialiser ------------------------------------------------------------


	@Override
	public void initialise(final ValidMoment annotation) {
		assert annotation != null;

		this.past = annotation.past();

		if (StringHelper.isBlank(annotation.min()))
			this.lowerLimit = PropertyHelper.getRequiredProperty("acme.data.moment.mininum", Date.class);
		else
			this.lowerLimit = ConversionHelper.convert(annotation.min(), Date.class);

		if (this.past)
			this.upperLimit = null; // HINT: compute on the fly with respect to the current moment.
		else if (StringHelper.isBlank(annotation.max()))
			this.upperLimit = PropertyHelper.getRequiredProperty("acme.data.moment.maximum", Date.class);
		else
			this.upperLimit = ConversionHelper.convert(annotation.max(), Date.class);
	}

	// AbstractValidator interface --------------------------------------------

	@Override
	public boolean isValid(final Date value, final ConstraintValidatorContext context) {
		// HINT: value can be null
		assert context != null;

		boolean result;
		Date actualLowerLimit, actualUpperLimit;
		String lowerLocalisedLimit, upperLocalisedLimit;

		actualLowerLimit = this.lowerLimit;
		actualUpperLimit = this.upperLimit != null ? this.upperLimit : MomentHelper.getCurrentMoment();

		if (value == null)
			result = true;
		else {
			result = MomentHelper.isInRange(value, actualLowerLimit, actualUpperLimit);
			if (!result) {
				lowerLocalisedLimit = ConversionHelper.convert(actualLowerLimit, String.class);
				upperLocalisedLimit = ConversionHelper.convert(actualUpperLimit, String.class);
				HibernateHelper.replaceParameter(context, "placeholder", "acme.validation.range.message", lowerLocalisedLimit, upperLocalisedLimit);
			}
		}

		return result;
	}

}
