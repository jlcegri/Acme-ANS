/*
 * HibernateHelper.java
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

import java.util.List;

import javax.validation.ConstraintValidatorContext;

import org.hibernate.internal.util.StringHelper;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintViolationCreationContext;

import acme.client.helpers.MessageHelper;

public abstract class HibernateHelper {

	// Constructors -----------------------------------------------------------

	protected HibernateHelper() {
	}

	// Business methods -------------------------------------------------------

	public static void replaceMessage(final ConstraintValidatorContext context, final String newParameter, final Object... arguments) {
		assert context != null && context instanceof HibernateConstraintValidatorContext;
		assert !StringHelper.isBlank(newParameter);
		// HINT: arguments can be null

		HibernateHelper.replaceParameter(context, "message", newParameter, arguments);
	}

	public static void replaceParameter(final ConstraintValidatorContext context, final String oldParameter, final String newParameter, final Object... arguments) {
		assert context != null && context instanceof HibernateConstraintValidatorContext;
		assert !StringHelper.isBlank(oldParameter);
		assert !StringHelper.isBlank(newParameter);
		// HINT: arguments can be null

		String text;
		HibernateConstraintValidatorContext hibernateContext;

		text = MessageHelper.getMessage(newParameter, arguments);
		hibernateContext = context.unwrap(HibernateConstraintValidatorContext.class);
		hibernateContext.addMessageParameter(oldParameter, text);
	}

	public static void state(final ConstraintValidatorContext context, final boolean condition, final String property, final String code, final Object... arguments) {
		assert context != null && context instanceof HibernateConstraintValidatorContext;
		assert !StringHelper.isBlank(property);
		assert !StringHelper.isBlank(code);
		assert arguments != null;  // HINT: there can be null arguments

		String text;
		HibernateConstraintValidatorContext hibernateContext;

		if (!condition) {
			text = MessageHelper.getMessage(code, arguments);

			hibernateContext = context.unwrap(HibernateConstraintValidatorContext.class);
			hibernateContext.disableDefaultConstraintViolation();

			// HINT: don't get the builder in a variable sin each method call returns a different builder!
			hibernateContext.buildConstraintViolationWithTemplate(text) //
				.addPropertyNode(property) //
				.addConstraintViolation();
		}
	}

	@SuppressWarnings("unchecked")
	public static boolean hasErrors(final ConstraintValidatorContext context) {
		assert context != null && context instanceof HibernateConstraintValidatorContext;

		boolean result;
		ConstraintValidatorContextImpl hibernateContext;
		List<ConstraintViolationCreationContext> violations;
		ConstraintViolationCreationContext first;

		hibernateContext = (ConstraintValidatorContextImpl) context.unwrap(HibernateConstraintValidatorContext.class);
		violations = (List<ConstraintViolationCreationContext>) ReflectionHelper.readField(hibernateContext, "constraintViolationCreationContexts");
		if (violations == null || violations.isEmpty())
			result = false;
		else if (violations.size() > 1)
			result = true;
		else {
			first = violations.get(0);
			result = !StringHelper.isBlank(first.getPath().asString());
		}

		return result;
	}

}
