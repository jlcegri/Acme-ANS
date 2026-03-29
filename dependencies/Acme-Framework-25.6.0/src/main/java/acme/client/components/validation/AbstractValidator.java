/*
 * AbstractValidator.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.components.validation;

import java.lang.annotation.Annotation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;

import acme.client.helpers.StringHelper;
import acme.internals.helpers.HibernateHelper;
import lombok.Getter;

@Validator
public abstract class AbstractValidator<A extends Annotation, T> implements ConstraintValidator<A, T> {

	// Internal state ---------------------------------------------------------

	@Getter
	private A annotation;

	// Initialisers -----------------------------------------------------------


	@Override
	public void initialize(final A annotation) {
		this.annotation = annotation;
		//SpringHelper.autowire(this);
		this.initialise(annotation);
	}

	protected void initialise(final A annotation) {
	}

	// Utility methods --------------------------------------------------------

	protected void state(final ConstraintValidatorContext context, final boolean condition, final String property, final String code, final Object... arguments) {
		assert context != null && context instanceof ConstraintValidatorContextImpl;
		assert !StringHelper.isBlank(property);
		assert !StringHelper.isBlank(code);
		assert arguments != null;

		HibernateHelper.state(context, condition, property, code, arguments);
	}

	protected boolean hasErrors(final ConstraintValidatorContext context) {
		assert context != null && context instanceof ConstraintValidatorContextImpl;

		boolean result;

		result = HibernateHelper.hasErrors(context);

		return result;
	}

}
