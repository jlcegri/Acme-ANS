/*
 * AnonymousSystemController.java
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

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import acme.client.controllers.GuiController;

@GuiController
public class AnonymousSystemController {

	// Endpoints --------------------------------------------------------------

	@GetMapping("/anonymous/system/sign-in")
	public ModelAndView signIn(@RequestParam final Map<String, String> params) {
		assert params != null;

		ModelAndView result;

		result = new ModelAndView();
		result.setViewName("master/sign-in");
		result.addObject("username", "");
		result.addObject("password", "");
		result.addObject("remember", false);

		return result;
	}

	// HINT: There is no post /anonymous/system/sign-in end point or get/post 
	// HINT+ /authenticated/system/sign-out end points because the actual sign-in  
	// HINT+ and sign-out processes are controlled by the Spring Framework.

}
