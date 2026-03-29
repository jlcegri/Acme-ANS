/*
 * LocaleInterceptor.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.interposers;

import java.util.Locale;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.LocaleUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.WebUtils;

import acme.internals.helpers.ServletHelper;

public class LocaleInterceptor implements HandlerInterceptor {

	// HandlerInterceptor interface -------------------------------------------

	@Override
	public boolean preHandle(final HttpServletRequest request, final HttpServletResponse response, final Object handler) throws ServletException {
		assert request != null;
		assert response != null;
		assert handler != null;

		String parameter;
		Cookie cookie;
		Locale locale;

		parameter = request.getParameter("locale");
		if (parameter == null) {
			cookie = WebUtils.getCookie(request, "locale");
			parameter = cookie != null ? cookie.getValue() : "en";
		}

		// TODO: how can the "sameSite" property be set to "Strict"?
		cookie = new Cookie("locale", parameter);
		cookie.setPath(ServletHelper.getRequestContextPath(request));
		cookie.setMaxAge((int) TimeUnit.DAYS.toSeconds(15));

		response.addCookie(cookie);

		locale = LocaleUtils.toLocale(parameter);
		LocaleContextHolder.setLocale(locale);

		return true;
	}

}
