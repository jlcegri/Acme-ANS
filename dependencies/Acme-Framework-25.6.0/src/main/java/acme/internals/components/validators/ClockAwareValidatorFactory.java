/*
 * ClockAwareValidatorFactory.java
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

import org.hibernate.validator.BaseHibernateValidatorConfiguration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import acme.internals.components.clocks.DefaultClockProvider;

public class ClockAwareValidatorFactory extends LocalValidatorFactoryBean {

	// LocalValidatorFactoryBean interface ------------------------------------

	@Override
	protected void postProcessConfiguration(final javax.validation.Configuration<?> configuration) {
		configuration.clockProvider(DefaultClockProvider.INSTANCE);
		configuration.addProperty(BaseHibernateValidatorConfiguration.TEMPORAL_VALIDATION_TOLERANCE, "1");
	}

}
