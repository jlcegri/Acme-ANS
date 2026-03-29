/*
 * Tableau.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.console;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import acme.client.helpers.CollectionHelper;
import acme.client.helpers.StringHelper;
import de.vandermeer.asciitable.AT_ColumnWidthCalculator;
import de.vandermeer.asciitable.AsciiTable;
import de.vandermeer.asciitable.CWC_LongestWordMax;
import de.vandermeer.skb.interfaces.transformers.textformat.TextAlignment;

public class Tableau {

	// Constructors -----------------------------------------------------------

	public Tableau() {
		this.canvas = new AsciiTable();
		this.canvas.setTextAlignment(TextAlignment.JUSTIFIED_LEFT);
		this.canvas.getRenderer().setCWC(Tableau.COLUMN_CONFIG);
	}


	static {
		Tableau.MAX_WIDTH = 120;
		Tableau.COLUMN_CONFIG = new CWC_LongestWordMax(Tableau.MAX_WIDTH);
	}

	// Internal state ---------------------------------------------------------

	private AsciiTable						canvas;
	private List<String>					headers;
	private boolean							initialised;
	private boolean							closed;

	private static AT_ColumnWidthCalculator	COLUMN_CONFIG;
	private static int						MAX_WIDTH;

	// Properties -------------------------------------------------------------


	public boolean isInitialised() {
		return this.initialised;
	}

	public boolean isClosed() {
		return this.closed;
	}

	// Business methods -------------------------------------------------------

	public void setHeaders(final List<String> headers) {
		assert !CollectionHelper.someNull(headers);
		assert !this.isInitialised();

		this.headers = headers;

		this.canvas.addRule();
		this.canvas.addRow(this.headers);
		this.canvas.addRule();

		this.initialised = true;
	}

	public void addRows(final List<Map<String, String>> tests) {
		assert !CollectionHelper.someNull(tests);
		assert this.isInitialised() && !this.isClosed();

		for (Map<String, String> test : tests)
			this.addRow(test);
	}

	public void addRow(final Map<String, String> row) {
		assert row != null;
		assert this.isInitialised() && !this.isClosed();

		List<String> buffer;

		for (int i = 0; i < row.size(); i++) {
			buffer = new ArrayList<String>();
			for (String parameter : this.headers) {
				String text;

				text = row.getOrDefault(parameter, "");
				text = text.replaceAll("\r\n|\n\r|\n|\r|\f", "\u23ce");
				text = text.replace("\t", "\u2b7e");
				text = text.replace("\u000b", "\u2b7f");
				text = text.replace("\b", "\u02ff");
				text = text.replace(" ", "\u00b7");
				// text = text.replace(" ", "\u2423");

				if (text.length() >= Tableau.MAX_WIDTH)
					text = String.format("%s\u2026", text.substring(0, Tableau.MAX_WIDTH - 1));
				if (StringHelper.isBlank(text))
					text = " ";
				buffer.add(text);
			}
			this.canvas.addRow(buffer);
		}
	}

	public void close() {
		assert this.isInitialised() && !this.isClosed();

		this.closed = true;

		this.canvas.addRule();
	}

	public String render() {
		assert this.isClosed();

		String result;

		result = this.canvas.render();

		return result;
	}

}
