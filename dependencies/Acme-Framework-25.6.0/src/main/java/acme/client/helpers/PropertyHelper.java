/*
 * PropertyHelper.java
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

import org.springframework.core.env.Environment;

public abstract class PropertyHelper {

	// Constructors -----------------------------------------------------------

	protected PropertyHelper() {
	}

	// Business methods -------------------------------------------------------

	public static String getRequiredProperty(final String name) {
		assert !StringHelper.isBlank(name);

		String result;
		Environment environment;

		environment = SpringHelper.getEnvironment();
		result = environment.getRequiredProperty(name);

		return result;
	}

	public static <T> T getRequiredProperty(final String name, final Class<T> clazz) {
		assert !StringHelper.isBlank(name);
		assert clazz != null;

		T result;
		Environment environment;

		environment = SpringHelper.getEnvironment();
		result = environment.getRequiredProperty(name, clazz);

		return result;
	}

	public static String getProperty(final String name) {
		assert !StringHelper.isBlank(name);

		String result;
		Environment environment;

		environment = SpringHelper.getEnvironment();
		result = environment.getProperty(name);

		return result;
	}

	public static <T> T getProperty(final String name, final Class<T> clazz) {
		assert !StringHelper.isBlank(name);
		assert clazz != null;

		T result;
		Environment environment;

		environment = SpringHelper.getEnvironment();
		result = environment.getProperty(name, clazz);

		return result;
	}

	public static String getProperty(final String name, final String defaultValue) {
		assert !StringHelper.isBlank(name);
		// HINT: defaultValue can be null

		String result;
		Environment environment;

		environment = SpringHelper.getEnvironment();
		result = environment.getProperty(name, defaultValue);

		return result;
	}

	public static <T> T getProperty(final String name, final Class<T> clazz, final T defaultValue) {
		assert !StringHelper.isBlank(name);
		assert clazz != null;
		// HINT: defaultValue can be null

		T result;
		Environment environment;

		environment = SpringHelper.getEnvironment();
		result = environment.getProperty(name, clazz, defaultValue);

		return result;
	}

	// Scrap ------------------------------------------------------------------

	//	public static String findProperty(final Properties properties, final String property) {
	//		assert properties != null;
	//		assert !StringHelper.isBlank(property);
	//
	//		String result;
	//		Object value;
	//
	//		value = properties.get(property);
	//		if (value == null)
	//			throw new IllegalArgumentException(String.format("Property `%s' was not found.", property));
	//		if (!(value instanceof String))
	//			throw new IllegalArgumentException(String.format("Property `%s' is not a string.", property));
	//		result = (String) value;
	//		if (StringHelper.isBlank(result))
	//			throw new IllegalArgumentException(String.format("Property `%s' is blank.", property));
	//
	//		return result;
	//	}

	//	public static void print(final Map<String, Object> properties) {
	//		assert properties != null;
	//
	//		String name, value;
	//
	//		for (final Entry<String, Object> entry : properties.entrySet()) {
	//			name = entry.getKey();
	//			value = StringEscapeUtils.escapeJava(entry.getValue().toString());
	//			System.out.println(String.format("%s=%s", name, value)); // NOSONAR
	//		}
	//	}

}
