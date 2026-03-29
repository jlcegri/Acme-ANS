/*
 * UrlValidator.java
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

import java.net.URI;
import java.net.URISyntaxException;

import javax.validation.ConstraintValidatorContext;

import acme.client.components.validation.AbstractValidator;
import acme.client.components.validation.ValidUrl;
import acme.client.components.validation.Validator;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.HibernateHelper;
import acme.internals.helpers.ServletHelper;

@Validator
public class UrlValidator extends AbstractValidator<ValidUrl, String> {

	// Internal state ---------------------------------------------------------

	private boolean remote;

	// Initialiser ------------------------------------------------------------


	@Override
	public void initialise(final ValidUrl annotation) {
		assert annotation != null;

		this.remote = annotation.remote();
	}

	// AbstractValidator interface --------------------------------------------

	@Override
	public boolean isValid(final String value, final ConstraintValidatorContext context) {
		// HINT: value can be blank
		assert context != null;

		boolean result;
		URI uri;
		int port;
		String scheme, host;

		if (StringHelper.isBlank(value))
			result = true;
		else {
			try {
				uri = new URI(value);
				if (!this.remote)
					result = true;
				else {
					scheme = uri.getScheme();
					port = uri.getPort();
					host = uri.getHost();

					result = !StringHelper.isBlank(scheme) && StringHelper.anyOf(scheme, "http|https") && //
						(port == -1 || port == 80 || port == 443) && //
						!StringHelper.isBlank(host) && ServletHelper.isRemoteHost(host, false) && //
						uri.getUserInfo() == null && !uri.isOpaque();
				}
				result = result && value.length() <= 255;

			} catch (final URISyntaxException oops) {
				result = false;
			}

			if (!result)
				HibernateHelper.replaceParameter(context, "placeholder", "org.hibernate.validator.constraints.URL.message");
		}

		return result;
	}

}
