/*
 * MessageHelper.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.helpers;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

public abstract class MessageHelper {

	// Constructors -----------------------------------------------------------

	protected MessageHelper() {
	}

	// Business methods -------------------------------------------------------

	public static String getMessage(final String code, final Object... arguments) {
		assert !StringHelper.isBlank(code);
		// HINT: arguments can be null

		String result;
		Locale locale;

		locale = LocaleContextHolder.getLocale();
		result = MessageHelper.getMessage(code, locale, arguments);

		return result;
	}

	public static String getMessage(final String code, final Locale locale, final Object... arguments) {
		assert !StringHelper.isBlank(code);
		assert locale != null;
		// HINT: arguments can be null

		String result;
		MessageSource messageSource;

		messageSource = SpringHelper.getBean(MessageSource.class);
		result = messageSource.getMessage(code, arguments, code, locale);
		if (result != null)
			result = result.trim();

		return result;
	}

}
