/*
 * ValidationConfiguration.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import acme.internals.components.extensions.ExtendedMessageSource;
import acme.internals.components.validators.AutowiringConstraintValidatorFactory;
import acme.internals.components.validators.ClockAwareValidatorFactory;

@Configuration
public class ValidationConfiguration {

	// Constructor ------------------------------------------------------------

	protected ValidationConfiguration() {
	}

	// Internal state ---------------------------------------------------------


	@Autowired
	private AutowireCapableBeanFactory factory;

	// Beans ------------------------------------------------------------------


	@Bean
	public LocalValidatorFactoryBean validator() {
		LocalValidatorFactoryBean result;
		ExtendedMessageSource messageSource;
		AutowiringConstraintValidatorFactory validationFactory;

		messageSource = new ExtendedMessageSource("Validator");
		messageSource.setDefaultEncoding("utf-8");
		messageSource.setFallbackToSystemLocale(false);
		messageSource.setUseCodeAsDefaultMessage(false);
		messageSource.setCacheSeconds(10);
		messageSource.setBasenames("/WEB-INF/views/validation*.i18n", "/WEB-INF/views/**/validation*.i18n");

		validationFactory = new AutowiringConstraintValidatorFactory(this.factory);

		result = new ClockAwareValidatorFactory();
		result.setValidationMessageSource(messageSource);
		result.setConstraintValidatorFactory(validationFactory);

		return result;
	}

}
