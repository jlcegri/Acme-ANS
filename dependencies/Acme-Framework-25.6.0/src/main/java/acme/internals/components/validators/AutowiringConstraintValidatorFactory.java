/*
 * AutowiringConstraintValidatorFactory.java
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

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorFactory;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;

public class AutowiringConstraintValidatorFactory implements ConstraintValidatorFactory {

	// Internal state ---------------------------------------------------------

	private AutowireCapableBeanFactory factory;

	// Constructors -----------------------------------------------------------


	public AutowiringConstraintValidatorFactory(final AutowireCapableBeanFactory factory) {
		assert factory != null;

		this.factory = factory;
	}

	// Properties -------------------------------------------------------------

	public boolean isInitialised() {
		boolean result;

		result = this.factory != null;

		return result;
	}

	// ConstraintValidatorFactory interface -----------------------------------

	@Override
	public <T extends ConstraintValidator<?, ?>> T getInstance(final Class<T> validatorClazz) {
		assert validatorClazz != null;
		assert this.isInitialised();

		T result;

		result = this.factory.createBean(validatorClazz);

		return result;
	}

	@Override
	public void releaseInstance(final ConstraintValidator<?, ?> validator) {
		assert validator != null;
		assert this.isInitialised();

		this.factory.destroyBean(validator);
	}

}
