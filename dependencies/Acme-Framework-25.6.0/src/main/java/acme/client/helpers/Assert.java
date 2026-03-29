/*
 * Assert.java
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

public class Assert {

	// Constructors -----------------------------------------------------------

	protected Assert() {
	}

	// Business methods -------------------------------------------------------

	public static void state(final boolean expression, final String code, final Object... arguments) {
		assert !StringHelper.isBlank(code);
		assert arguments != null;  // HINT: some arguments can be blank.

		Locale locale;

		locale = Locale.getDefault();
		Assert.state(expression, locale, code, arguments);
	}

	public static void state(final boolean expression, final Locale locale, final String code, final Object... arguments) {
		assert locale != null;
		assert !StringHelper.isBlank(code);
		assert arguments != null;  // HINT: some arguments can be blank.

		String message;

		if (!expression) {
			message = MessageHelper.getMessage(code, locale, arguments);
			throw new AssertionError(message);
		}
	}

}
