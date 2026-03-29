/*
 * CollectionHelper.java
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

import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import acme.internals.components.adts.EnumerationIterable;

public abstract class CollectionHelper {

	// Constructors -----------------------------------------------------------

	protected CollectionHelper() {
	}

	// Business methods -------------------------------------------------------

	public static boolean someNull(final Object[] array) {
		// HINT: array can be null and can contain nulls

		boolean result;

		if (array == null)
			result = true;
		else {
			result = false;
			for (int index = 0; !result && index < array.length; index++)
				result = array[index] == null;
		}

		return result;
	}

	public static boolean someNull(final Iterable<?> collection) {
		// HINT: collection can be null and can contain nulls

		boolean result;
		Iterator<?> iterator;

		if (collection == null)
			result = true;
		else {
			result = false;
			iterator = collection.iterator();
			while (!result && iterator.hasNext()) {
				Object object;

				object = iterator.next();
				result = object == null;
			}
		}

		return result;
	}

	public static <E> Iterable<E> toIterable(final Enumeration<E> target) {
		assert target != null;

		Iterable<E> result;

		result = new EnumerationIterable<E>(target);

		return result;
	}

	public static <E extends Enum<?>> Collection<E> toCollection(final Class<E> target) {
		assert target != null;

		Collection<E> result;
		E[] values;

		values = target.getEnumConstants();
		result = Arrays.asList(values);

		return result;
	}

	@SuppressWarnings("unchecked")
	public static <K, V> Map<K, V> mapOf(final Class<?> K, final Class<?> V, final Object... args) {
		assert K != null;
		assert V != null;
		assert args != null && args.length % 2 == 0;

		Map<K, V> result;

		result = new LinkedHashMap<>();
		for (int i = 0; i < args.length; i += 2) {
			K key;
			V value;

			key = (K) args[i];
			value = (V) args[i + 1];

			result.put(key, value);
		}

		return result;
	}

}
