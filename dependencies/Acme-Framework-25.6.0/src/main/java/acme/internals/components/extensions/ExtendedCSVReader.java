/*
 * ExtendedCSVReader.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.extensions;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import acme.client.helpers.StringHelper;

public class ExtendedCSVReader extends CSVReader {

	// Constructors -----------------------------------------------------------

	public ExtendedCSVReader(final Reader reader) {
		super(reader);

		try {
			this.headers = super.readNext();
		} catch (Throwable oops) {
			throw new RuntimeException(oops);
		}
	}

	// Internal state ---------------------------------------------------------


	private String[] headers;

	// CSVReader interface ----------------------------------------------------


	@Override
	public String[] readNext() throws IOException, CsvValidationException {
		String[] result;

		result = super.readNext();
		while (result != null && (result.length == 1 && StringHelper.isBlank(result[0]) || result[0].trim().startsWith("#")))
			result = super.readNext();

		return result;
	}

	// Business methods -------------------------------------------------------

	public Map<String, String> readMap() {
		Map<String, String> result;
		String[] data;

		try {
			data = this.readNext();
			if (data == null)
				result = null;
			else {
				assert data.length == this.headers.length : //
					String.format("Expected %d columns at line %d, but got %s", this.headers.length, super.getLinesRead(), data.length);
				result = new HashMap<String, String>();
				for (int index = 0; index < data.length; index++)
					result.put(this.headers[index], data[index]);
			}
		} catch (Throwable oops) {
			throw new RuntimeException(oops);
		}

		return result;
	}

}
