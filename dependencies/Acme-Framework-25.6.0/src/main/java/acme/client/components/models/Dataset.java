/*
 * Dataset.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.components.models;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.Set;

import acme.client.helpers.PrinterHelper;
import acme.client.helpers.StringHelper;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
public class Dataset extends LinkedHashMap<String, Object> {

	// Serialisation identifier ------------------------------------------------

	private static final long serialVersionUID = 1L;

	// Object interface -------------------------------------------------------


	@Override
	public String toString() {
		StringBuilder result;

		result = new StringBuilder();
		for (final Entry<String, Object> entry : this.entrySet()) {
			String key;
			Object object;

			key = entry.getKey();
			object = entry.getValue();

			result.append(key);
			result.append(" = ");
			PrinterHelper.printObject(result, object, true);
			result.append("; ");
		}

		return result.toString();
	}

	// Business methods -------------------------------------------------------

	public Dataset filterIn(final String... properties) {
		assert !StringHelper.someBlank(properties);
		for (final String property : properties)
			assert this.containsKey(property) : String.format("Property '%s' not found in dataset", property);

		Dataset result;

		result = new Dataset();
		for (final String property : properties) {
			Object object;

			object = this.get(property);
			result.put(property, object);
		}

		return result;
	}

	public Dataset filterOut(final String... properties) {
		assert !StringHelper.someBlank(properties);
		for (final String property : properties)
			assert this.containsKey(property) : String.format("Property '%s' not found in dataset", property);

		Dataset result;
		Set<String> hash;

		result = new Dataset();
		hash = Set.of(properties);
		for (final String property : this.keySet()) {
			Object object;

			if (!hash.contains(property)) {
				object = this.get(property);
				result.put(property, object);
			}
		}

		return result;
	}

}
