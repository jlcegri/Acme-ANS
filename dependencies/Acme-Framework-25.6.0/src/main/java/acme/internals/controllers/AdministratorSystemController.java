/*
 * AdministratorSystemController.java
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

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import acme.Launcher;
import acme.client.components.principals.Administrator;
import acme.client.controllers.GuiController;
import acme.client.helpers.Assert;
import acme.client.helpers.PrincipalHelper;
import acme.client.helpers.SpringHelper;
import acme.client.helpers.StringHelper;

@GuiController
public class AdministratorSystemController {

	// Endpoints --------------------------------------------------------------

	@GetMapping("/administrator/system/populate-initial")
	public ModelAndView populateInitial() {
		Assert.state(PrincipalHelper.get().hasRealmOfType(Administrator.class), "acme.default.error.not-authorised");

		ModelAndView result;

		result = this.doPopulate("initial");

		return result;
	}

	@GetMapping("/administrator/system/populate-sample")
	public ModelAndView populateSample() {
		Assert.state(PrincipalHelper.get().hasRealmOfType(Administrator.class), "acme.default.error.not-authorised");

		ModelAndView result;

		result = this.doPopulate("sample");

		return result;
	}

	@GetMapping("/administrator/system/shut-down")
	public void shutDown() {
		Assert.state(PrincipalHelper.get().hasRealmOfType(Administrator.class), "acme.default.error.not-authorised");

		ConfigurableApplicationContext context;

		context = SpringHelper.getContext();
		Launcher.exit(context);
	}

	// Ancillary methods ------------------------------------------------------

	protected ModelAndView doPopulate(final String descriptor) {
		assert !StringHelper.isBlank(descriptor) && StringHelper.anyOf(descriptor, "none|initial|sample");
		Assert.state(PrincipalHelper.get().hasRealmOfType(Administrator.class), "acme.default.error.not-authorised");

		ModelAndView result;

		try {
			Launcher.reset(false, descriptor);
			PrincipalHelper.handleUpdate();
			result = new ModelAndView();
			result.setViewName("fragments/welcome");
			result.addObject("_globalSuccessMessage", "acme.default.global.message.success");
		} catch (final Throwable oops) {
			result = new ModelAndView();
			result.setViewName("master/panic");
			result.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
			result.addObject("_globalErrorMessage", "acme.default.global.message.error");
			result.addObject("_oops", oops);
		}

		return result;
	}

}
