/*
 * MathHelper.java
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

import java.util.Collection;
import java.util.Set;

import org.apache.commons.collections4.Bag;
import org.apache.commons.collections4.bag.HashBag;

public class MathHelper {

	// Constructors -----------------------------------------------------------

	protected MathHelper() {
	}

	// Business methods -------------------------------------------------------

	public static int[] computeDigits(final double value) {
		int[] result;

		String[] parts;
		int integerDigits, fractionalDigits;

		parts = String.valueOf(value).split("\\.");
		integerDigits = parts[0].length();
		fractionalDigits = parts.length > 1 ? parts[1].length() : 0;

		result = new int[] {
			integerDigits, fractionalDigits
		};

		return result;
	}

	public static int ceilingPowerOfTwo(final int value) {
		int result;

		result = 1 << -Integer.numberOfLeadingZeros(value - 1);

		return result;
	}

	public static boolean checkLuhn(final String value) {
		assert !StringHelper.isBlank(value) && value.length() >= 2 && StringHelper.matches(value, "^\\d+$");

		boolean result;
		int length, sum, check;
		boolean even;

		length = value.length();
		sum = 0;
		even = true;
		for (int index = length - 2; index >= 0; index--) {
			int digit;

			digit = Character.getNumericValue(value.charAt(index));
			digit <<= even ? 1 : 0;
			sum += digit > 9 ? digit - 9 : digit;
			even = !even;
		}
		check = Character.getNumericValue(value.charAt(length - 1));

		result = (sum + check) % 10 == 0;

		return result;
	}

	public static <T> double computeSimpson(final Collection<T> data) {
		assert data != null;

		double result;
		Bag<T> bag;
		int counter, repetitions;
		double numerator, denominator;

		counter = data.size();
		if (counter < 2)
			result = 0;
		else {
			bag = new HashBag<T>();
			bag.addAll(data);
			numerator = 0.00;
			for (T value : bag.uniqueSet()) {
				repetitions = bag.getCount(value);
				numerator += (double) repetitions * (double) (repetitions - 1);
			}
			denominator = (double) counter * (double) (counter - 1);
			result = numerator / denominator;
		}

		return result;
	}

	public static <T> double computeEntropy(final Collection<T> data) {
		assert data != null;

		double result;
		Bag<T> bag;
		Set<T> unique;
		int counter;
		double frecuency, numerator, denominator;
		final double log2 = Math.log(2);

		counter = data.size();
		if (counter == 0)
			result = 0.00;
		else {
			bag = new HashBag<T>();
			bag.addAll(data);
			unique = bag.uniqueSet();
			numerator = 0.00;
			for (T value : unique) {
				frecuency = (double) bag.getCount(value) / (double) counter;
				numerator -= frecuency * (Math.log(frecuency) / log2);
			}
			denominator = Math.log(unique.size()) / log2;
			result = denominator != 0.00 ? numerator / denominator : 0.00;
		}

		return result;
	}

}
