/*
 * TesterReplayer.java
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

import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

import acme.Launcher;
import acme.client.helpers.CollectionHelper;
import acme.client.helpers.ConversionHelper;
import acme.client.helpers.FileHelper;
import acme.client.helpers.StringHelper;
import acme.client.testing.Oracle;
import acme.internals.components.adts.FileRecord;
import acme.internals.helpers.JsonHelper;
import acme.internals.helpers.SerialisationHelper;
import acme.internals.helpers.ServletHelper;
import lombok.CustomLog;

@Component
@CustomLog
public class TesterReplayer {

	// Constructors -----------------------------------------------------------

	public TesterReplayer() {
	}

	// Business methods -------------------------------------------------------

	public void replay(final String folder, final String type) {
		assert !StringHelper.isBlank(folder);
		assert !StringHelper.isBlank(type);

		final List<File> files;

		files = FileHelper.listFiles(folder, type);
		for (File file : files) {
			assert file.isFile() && file.canRead();
			this.replay(file);
		}
	}

	public void replay(final File... files) {
		assert !CollectionHelper.someNull(files) && files.length >= 1;

		for (File file : files) {
			assert file.isFile() && file.canRead();
			this.replay(file);
		}
	}

	public void replay(final File traceFile) {
		assert traceFile != null && traceFile.isFile() && traceFile.canRead();

		List<FileRecord<Oracle>> script;
		AcmeBrowser browser;
		boolean needsReset;

		script = SerialisationHelper.read(SerialisationHelper.Format.CSV, traceFile, Oracle.class);
		TesterReplayer.logger.info("Loaded {} requests from {}", script.size(), traceFile.getPath());

		Launcher.reset(false, "sample");
		browser = new AcmeBrowser();
		needsReset = false;

		TesterReplayer.logger.info("Replaying {}...", traceFile.getPath());

		for (final FileRecord<Oracle> record : script) {
			String comment;
			Oracle oracle;
			ReplayResult testerResult;
			String explanation;

			oracle = record.getObject();
			comment = record.getComment();
			if (oracle != null) {
				if (!oracle.isPhantomRequest()) {
					testerResult = this.checkRequest(browser, oracle);
					if (!StringHelper.isBlank(testerResult.getOops())) {
						explanation = String.format( //
							"FAILED %s %s (request-id=\"%s\", input=\"%s\"): %s", //
							testerResult.getMethod(), testerResult.getPath(), testerResult.getRequestId(), testerResult.getInput(), testerResult.getOops());
						TesterReplayer.logger.info("{}", explanation);
					}
				}
			} else {
				assert comment != null;
				if (StringHelper.startsWith(comment, "# RESET", true)) {
					if (needsReset) {
						Launcher.reset(false, "sample");
						browser.reset();
					}
					needsReset = true;
				}
				TesterReplayer.logger.info("{}", comment);
			}
		}
	}

	// Ancillary methods ------------------------------------------------------

	protected ReplayResult checkRequest(final AcmeBrowser browser, final Oracle oracle) {
		assert browser != null;
		assert oracle != null && !oracle.isPhantomRequest();

		ReplayResult result;
		Map<String, String> requestPayload, expectedPayload, actualPayload;
		Response response;
		long startTime, endTime;
		String body, payload;
		Document document;

		result = new ReplayResult();
		result.setRequestId(oracle.getRequestId());
		result.setMethod(oracle.getRequestMethod());
		result.setPath(String.format("%s%s%s", oracle.getRequestPath(), oracle.getRequestQuery().isBlank() ? "" : "?", oracle.getRequestQuery()));
		result.setInput(oracle.getRequestPayload());

		requestPayload = ServletHelper.decodeQuery(oracle.getRequestPayload());
		startTime = System.nanoTime();
		response = browser.request(oracle.getRequestMethod(), oracle.getRequestPath(), oracle.getRequestQuery(), requestPayload);
		assert response != null : String.format("Got null response for request %s.  Has your server died?", oracle.getRequestId());
		endTime = System.nanoTime();
		result.setElapsedTime(endTime - startTime);
		body = response.body(); // HINT: the response body must be consumed!

		this.stateSame(result, "status", response.statusCode(), oracle.getResponseStatus());

		if (!StringHelper.anyOf(oracle.getResponseStatus(), "302|404") && oracle.isUserRequest()) {
			this.stateSame(result, "content-type", response.contentType(), oracle.getResponseContentType());

			payload = null;
			if (StringHelper.startsWith(response.contentType(), "text/html", true)) {
				document = Jsoup.parse(body);
				payload = document.select("meta[name='payload']").attr("content");
			} else if (StringHelper.startsWith(response.contentType(), "application/json", true))
				payload = JsonHelper.toQueryString(body);

			if (payload != null) {
				result.setOutput(payload);
				actualPayload = ServletHelper.decodeQuery(payload);
				expectedPayload = ServletHelper.decodeQuery(oracle.getResponsePayload());
				this.stateSame(result, "payload", actualPayload, expectedPayload);
			}
		}

		return result;
	}

	protected void stateSame(final ReplayResult testerResult, final String subject, final Object actual, final Object expected) {
		assert testerResult != null;
		assert !StringHelper.isBlank(subject);
		// HINT: actual can be null
		// HINT: expected can be null

		boolean same;
		Object conversion;
		String oops;

		if (expected == null && actual == null)
			same = true;
		else if (expected == null && actual != null || expected != null && actual == null)  // NOSONAR
			same = false;
		else if (!ConversionHelper.canConvert(expected, actual.getClass()))
			same = false;
		else {
			conversion = ConversionHelper.convert(expected, actual.getClass());
			same = actual.equals(conversion);
		}

		if (!same) {
			oops = String.format("Expected '%s' to be '%s', but got '%s'.", subject, expected, actual);
			testerResult.accumulateOops(oops);
		}
	}

}
