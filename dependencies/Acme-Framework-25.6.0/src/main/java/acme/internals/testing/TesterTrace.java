/*
 * TesterTrace.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.testing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import acme.client.helpers.StringHelper;
import lombok.CustomLog;

@CustomLog
public class TesterTrace {

	// Constructors -----------------------------------------------------------

	public TesterTrace() {
		this.testMap = new LinkedHashMap<String, List<Map<String, String>>>();
		this.parameterMap = new LinkedHashMap<String, Set<String>>();
	}

	// Internal state ---------------------------------------------------------


	private Map<String, List<Map<String, String>>>	testMap;      // HINT: feature -> [parameter -> value]	
	private Map<String, Set<String>>				parameterMap; // HINT: feature -> [parameter]

	// Properties -------------------------------------------------------------


	public List<String> getFeatures() {
		List<String> result;
		Set<String> set;

		set = this.parameterMap.keySet();
		assert set.equals(this.testMap.keySet());
		result = new ArrayList<String>(set);

		return result;
	}

	public boolean isFeatureRegistered(final String feature) {
		assert !StringHelper.isBlank(feature);

		boolean result;

		result = this.testMap.containsKey(feature);
		assert !result || this.parameterMap.containsKey(feature);
		assert result || !this.parameterMap.containsKey(feature);

		return result;
	}

	public List<String> getParameters(final String feature) {
		assert !StringHelper.isBlank(feature) && this.isFeatureRegistered(feature);

		List<String> result;
		Set<String> set;

		set = this.parameterMap.get(feature);
		result = new ArrayList<String>(set);

		return result;
	}

	public List<Map<String, String>> getTests(final String feature) {
		assert !StringHelper.isBlank(feature) && this.isFeatureRegistered(feature);

		List<Map<String, String>> result;

		result = this.testMap.get(feature);

		return result;
	}

	// Business methods -------------------------------------------------------

	public void register(final String feature, final Map<String, String> payload) {
		assert !StringHelper.isBlank(feature);
		assert payload != null && payload.containsKey("request-id");

		Set<String> parameters;
		String requestId;
		List<Map<String, String>> updatedPayloads;
		Map<String, Map<String, String>> unindexedPayloads;
		Set<String> multiResponses;
		Pattern pattern;
		Matcher matcher;

		pattern = Pattern.compile("\\[(?<I>\\d+)\\]", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

		requestId = payload.get("request-id");

		parameters = this.parameterMap.computeIfAbsent(feature, k -> new TreeSet<String>());
		parameters.add("request-id");

		multiResponses = new HashSet<String>();

		unindexedPayloads = new HashMap<String, Map<String, String>>();

		for (final Entry<String, String> entry : payload.entrySet()) {
			String key, value, index;
			Map<String, String> map;

			key = entry.getKey().replaceAll("\\[\\d+\\]", "");
			value = entry.getValue();

			matcher = pattern.matcher(entry.getKey());
			index = matcher.find() ? matcher.group("I") : "*";

			if (!index.equals("*"))
				multiResponses.add(requestId);

			parameters.add(key);
			map = unindexedPayloads.computeIfAbsent(index, k -> new HashMap<String, String>());
			map.put(key, value);
		}

		for (final Entry<String, Map<String, String>> entry : unindexedPayloads.entrySet()) {
			Map<String, String> value;

			value = entry.getValue();
			value.put("request-id", requestId);
		}

		if (unindexedPayloads.isEmpty()) {
			Map<String, String> map;

			map = unindexedPayloads.computeIfAbsent("*", k -> new HashMap<String, String>());
			map.put("request-id", requestId);
		} else if (unindexedPayloads.size() > 1) {
			assert unindexedPayloads.containsKey("*");
			unindexedPayloads.remove("*");
		}

		updatedPayloads = this.testMap.computeIfAbsent(feature, k -> new ArrayList<Map<String, String>>());
		updatedPayloads.addAll(unindexedPayloads.values());

		assert this.testMap.containsKey(feature) && this.parameterMap.containsKey(feature);
	}

}
