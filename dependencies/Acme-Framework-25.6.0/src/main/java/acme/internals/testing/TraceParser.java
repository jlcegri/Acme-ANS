/*
 * TraceParser.java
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

import java.io.File;
import java.util.List;
import java.util.Map;

import acme.client.helpers.CollectionHelper;
import acme.client.helpers.FileHelper;
import acme.client.helpers.StringHelper;
import acme.client.testing.Oracle;
import acme.internals.components.adts.FileRecord;
import acme.internals.components.console.Tableau;
import acme.internals.helpers.SerialisationHelper;
import acme.internals.helpers.SerialisationHelper.Format;
import acme.internals.helpers.ServletHelper;
import lombok.CustomLog;

@CustomLog
public class TraceParser {

	// Constructors -----------------------------------------------------------

	public TraceParser() {
		this.analysis = new TesterTrace();
	}

	// Internal state ---------------------------------------------------------


	private TesterTrace analysis;

	// Properties -------------------------------------------------------------


	public TesterTrace getAnalysis() {
		return this.analysis;
	}

	// Business methods -------------------------------------------------------

	public void analyse(final String folder, final String type) {
		assert !StringHelper.isBlank(folder);
		assert !StringHelper.isBlank(type);

		final List<File> files;

		files = FileHelper.listFiles(folder, type);
		for (File file : files) {
			assert file.isFile() && file.canRead();
			this.analyse(file);
		}
	}

	public void analyse(final File... files) {
		assert !CollectionHelper.someNull(files) && files.length >= 1;

		for (File file : files) {
			assert file.isFile() && file.canRead();
			this.analyse(file);
		}
	}

	public void analyse(final File file) {
		assert file != null && file.isFile() && file.canRead();

		List<FileRecord<Oracle>> script;
		Oracle oracle;
		String path, feature, requestFeature, responseFeature;
		Map<String, String> requestPayload, responsePayload;

		TraceParser.logger.info("Analysing trace '{}'.", file.getAbsolutePath());
		script = SerialisationHelper.read(Format.CSV, file, Oracle.class);
		for (final FileRecord<Oracle> record : script) {
			oracle = record.getObject();
			if (oracle != null && ServletHelper.isFunctionalFeature(oracle.getRequestPath())) {
				path = oracle.getRequestPath();
				feature = String.format("%s %s/%s/%s",  //
					oracle.getRequestMethod(), //
					ServletHelper.getFeatureRole(path), //
					ServletHelper.getFeatureObject(path), //
					ServletHelper.getFeatureCommand(path) //
				);

				requestFeature = String.format("%s - REQUEST", feature);
				requestPayload = ServletHelper.decodeQuery(oracle.getRequestQuery());
				requestPayload.putAll(ServletHelper.decodeQuery(oracle.getRequestPayload()));
				requestPayload.put("request-id", oracle.getRequestId());
				this.analysis.register(requestFeature, requestPayload);

				responseFeature = String.format("%s - RESPONSE", feature);
				responsePayload = ServletHelper.decodeQuery(oracle.getResponsePayload());
				responsePayload.put("request-id", oracle.getRequestId());
				responsePayload.put("http-status", oracle.getResponseStatus());
				this.analysis.register(responseFeature, responsePayload);
			}
		}
	}

	public void showReport() {
		List<String> parameters;
		Tableau tableau;

		for (String feature : this.analysis.getFeatures()) {
			TraceParser.logger.info("** {}", feature);

			parameters = this.analysis.getParameters(feature);

			if (parameters.isEmpty())
				TraceParser.logger.info("[ ]");
			else {
				tableau = new Tableau();
				tableau.setHeaders(parameters);
				tableau.addRows(this.analysis.getTests(feature));
				tableau.close();
				TraceParser.logger.info("{}", tableau.render());
			}
		}
	}

}
