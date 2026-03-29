/*
 * ConsoleHelper.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.helpers;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.apache.commons.lang3.StringUtils;

import acme.client.helpers.StringHelper;
import acme.internals.components.exceptions.PassThroughException;

public class ConsoleHelper {

	// Internal state ---------------------------------------------------------

	private static InputStreamReader	stream;
	private static BufferedReader		reader;

	// Constructors -----------------------------------------------------------


	private ConsoleHelper() {
	}


	static {
		ConsoleHelper.stream = new InputStreamReader(System.in);
		ConsoleHelper.reader = new BufferedReader(ConsoleHelper.stream);
	}

	// Business methods -------------------------------------------------------


	public static String readCommand() {
		String result;
		StringBuilder buffer;
		String line;
		String prompt;
		boolean done;

		do {
			prompt = "> ";
			buffer = new StringBuilder();
			done = false;
			do {
				line = ConsoleHelper.readLine(prompt, false);
				if (line == null)
					line = "exit;";
				line = line.trim();
				if (line.endsWith(";")) {
					done = true;
					line = line.substring(0, line.length() - 1);
				}
				buffer.append(line);
				buffer.append(' ');
				prompt = "\t> ";
			} while (!done);
			result = StringUtils.trim(buffer.toString());
		} while (result.isEmpty());

		return result;
	}

	public static String readLine(final String prompt, final boolean ensureNotBlank) {
		assert !StringHelper.isBlank(prompt);

		String result;

		do {
			System.out.printf(prompt); // NOSONAR
			try {
				result = ConsoleHelper.reader.readLine();
				result = result != null ? result.trim() : "";
			} catch (final Throwable oops) {
				throw new PassThroughException(oops);
			}
		} while (StringHelper.isBlank(result) && !ensureNotBlank);

		return result;
	}

}
