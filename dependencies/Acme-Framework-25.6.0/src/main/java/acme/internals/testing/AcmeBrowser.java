/*
 * AcmeBrowser.java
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

import java.net.CookieManager;
import java.net.CookieStore;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.jsoup.Connection;
import org.jsoup.Connection.Response;
import org.jsoup.Jsoup;

import acme.client.helpers.PropertyHelper;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.ThrowableHelper;
import lombok.CustomLog;

@CustomLog
public class AcmeBrowser {

	// Constructors -----------------------------------------------------------

	public AcmeBrowser() {
		this.cookieManager = new CookieManager();
		this.cookieStore = this.cookieManager.getCookieStore();
		this.csrfToken = null;
	}

	// Internal state ---------------------------------------------------------


	private CookieManager	cookieManager;
	private CookieStore		cookieStore;
	private String			csrfToken;

	// Business methods -------------------------------------------------------


	public void reset() {
		this.cookieStore.removeAll();
		this.csrfToken = null;
	}

	public Response request(final String method, final String path, final String query, final Map<String, String> data) {
		assert StringHelper.anyOf(method, "GET|POST");
		assert !StringHelper.isBlank(path);
		assert query != null;
		// HINT: data can be null		

		Response result;
		String protocol, host, port, context, separator, url;
		Connection connection;
		Throwable auch;

		protocol = "http";
		host = "localhost";
		port = PropertyHelper.getRequiredProperty("server.port", String.class);
		context = PropertyHelper.getRequiredProperty("server.servlet.context-path", String.class);
		separator = StringHelper.isBlank(query) ? "" : query.startsWith("?") ? "" : "?";
		url = String.format("%s://%s:%s%s%s%s%s", protocol, host, port, context, path, separator, query);

		try {
			connection = Jsoup.connect(url);
			connection.cookieStore(this.cookieStore);
			connection.timeout((int) TimeUnit.MINUTES.toMillis(1));
			connection.method(Connection.Method.valueOf(method));
			connection.followRedirects(false);
			connection.header("Accept", "*/*");
			connection.postDataCharset("utf-8");
			connection.ignoreContentType(true);
			connection.ignoreHttpErrors(true);
			connection.userAgent("AcmeBrowser (Generic Platform) Gecko/generic Firefox/generic");

			if (method.equals("POST")) {
				if (data != null)
					connection.data(data);
				if (this.csrfToken != null) {
					connection.data("_csrf", this.csrfToken);
					connection.header("X-CSRF-TOKEN", this.csrfToken);
				}
			}

			result = connection.execute();
			this.csrfToken = result == null ? null : result.header("X-CSRF-TOKEN");
			auch = null;
		} catch (final Throwable oops) {
			String message;

			message = ThrowableHelper.toString(oops);
			AcmeBrowser.logger.error("{} while requesting {} {}", message, method, url);
			auch = oops;
			result = null;
		}

		assert auch != null ? result == null : result != null;

		return result;
	}

}
