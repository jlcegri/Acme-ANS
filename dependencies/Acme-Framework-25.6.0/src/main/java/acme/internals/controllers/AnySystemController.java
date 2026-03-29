/*
 * AnySystemController.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.controllers;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import acme.client.controllers.GuiController;
import acme.client.helpers.Assert;
import acme.client.helpers.MomentHelper;
import acme.client.helpers.RandomHelper;
import acme.internals.components.exceptions.PassThroughException;
import acme.internals.helpers.ServletHelper;
import lombok.CustomLog;

@GuiController
@CustomLog
public class AnySystemController {

	// Endpoints --------------------------------------------------------------

	@GetMapping("/")
	public ModelAndView index() {
		ModelAndView result;

		result = new ModelAndView();
		result.setViewName("redirect:/any/system/welcome");

		return result;
	}

	@GetMapping("/any/system/welcome")
	public ModelAndView welcome() {
		ModelAndView result;

		result = new ModelAndView();
		result.setViewName("fragments/welcome");

		return result;
	}

	@GetMapping("/any/system/company")
	public ModelAndView company() {
		final ModelAndView result;

		result = new ModelAndView();
		result.setViewName("fragments/company");

		return result;
	}

	@GetMapping("/any/system/license")
	public ModelAndView license() {
		final ModelAndView result;

		result = new ModelAndView();
		result.setViewName("fragments/license");

		return result;
	}

	@GetMapping("/any/system/panic")
	public ModelAndView panic(final HttpServletRequest request, final HttpServletResponse response) {
		assert request != null;
		assert response != null;

		ModelAndView result;

		result = new ModelAndView();
		result.setViewName("master/panic");
		result.setStatus(HttpStatus.valueOf(response.getStatus()));

		return result;
	}

	@GetMapping("/any/system/oops")
	public ModelAndView oops() {
		throw new RuntimeException("This exception was thrown for testing purposes!");
	}

	@GetMapping("/any/system/referrer")
	public ModelAndView referrer() {
		ModelAndView result;

		result = new ModelAndView();
		result.setViewName("master/referrer");

		return result;
	}

	@GetMapping("/any/system/easter-egg")
	public ModelAndView easterEgg() {
		ModelAndView result;

		result = new ModelAndView();
		result.setViewName("master/easter-egg");

		return result;
	}

	@GetMapping("/any/system/set-parameter")
	public ModelAndView setParameter( //
		final HttpServletRequest request, //
		@RequestParam(required = true, name = "key") final String key, //  
		@RequestParam(required = true, name = "value") final String value //
	) {
		// HINT: key can be null.
		// HINT: value can be null.
		assert request != null;

		ModelAndView result;
		Date moment;
		long seed;
		String message;

		try {
			Assert.state(ServletHelper.isLocalRequest(request), "acme.default.error.not-authorised");

			result = new ModelAndView();

			switch (key) {
			case "moment":
				moment = MomentHelper.parse(value, "yyyy/MM/dd HH:mm");
				AnySystemController.logger.info("Setting current moment to {}", moment.toString());
				MomentHelper.setCurrentMoment(moment);
				break;
			case "random":
				seed = Long.parseLong(value);
				AnySystemController.logger.info("Setting random seed to {}", seed);
				RandomHelper.setSeed(seed);
				break;
			default:
				message = String.format("Cannot set parameter '%s' to value '%s'.", key, value);
				throw new RuntimeException(message);
			}

			result.setViewName("redirect:/any/system/welcome");
		} catch (Throwable oops) {
			throw new PassThroughException(oops);
		}

		return result;
	}

	@GetMapping("/any/system/get-parameter")
	public ModelAndView getParameter( //
		final HttpServletRequest request, //
		@RequestParam(required = true, name = "key") final String key) {
		// HINT: key can be null.
		// HINT: value can be null.
		assert request != null;

		ModelAndView result;
		Date moment;
		long seed;
		String message;

		try {
			Assert.state(ServletHelper.isLocalRequest(request), "acme.default.error.not-authorised");

			result = new ModelAndView();

			switch (key) {
			case "moment":
				moment = MomentHelper.getCurrentMoment();
				AnySystemController.logger.info("Current moment is {}.", moment.toString());
				break;
			case "random":
				seed = RandomHelper.getSeed();
				AnySystemController.logger.info("Random seed is {}.", seed);
				RandomHelper.setSeed(seed);
				break;
			default:
				message = String.format("Cannot get parameter '%s'.", key);
				throw new RuntimeException(message);
			}

			result.setViewName("redirect:/any/system/welcome");
		} catch (Throwable oops) {
			throw new PassThroughException(oops);
		}

		return result;
	}

}
