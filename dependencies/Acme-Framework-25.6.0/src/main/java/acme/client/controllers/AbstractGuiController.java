/*
 * AbstractGuiController.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.controllers;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import acme.client.components.basis.AbstractObject;
import acme.client.components.basis.AbstractRealm;
import acme.client.components.models.Dataset;
import acme.client.components.models.Errors;
import acme.client.helpers.MomentHelper;
import acme.client.helpers.StringHelper;
import acme.client.services.AbstractGuiService;
import acme.client.services.AbstractService;
import acme.internals.components.exceptions.PassThroughException;
import acme.internals.controllers.ControllerMetadata;
import acme.internals.controllers.GuiResponse;
import acme.internals.helpers.ReflectionHelper;

@GuiController
public abstract class AbstractGuiController<R extends AbstractRealm, O extends AbstractObject> extends AbstractController<R, O> {

	// Command Management -----------------------------------------------------

	protected void addBasicCommand(final String command, final AbstractGuiService<R, O> service) {
		assert !StringHelper.isBlank(command) && !this.isCommandRegistered(command) && this.isCommandBasic(command);
		assert service != null;

		super.addBasicCommand(command, service);
		super.addHandler(command);
	}

	protected void addCustomCommand(final String command, final String superCommand, final AbstractGuiService<R, O> service) {
		assert !StringHelper.isBlank(command) && !this.isCommandRegistered(command) && !this.isCommandBasic(command);
		assert !StringHelper.isBlank(superCommand) && this.isCommandBasic(superCommand);
		assert service != null;

		super.addCustomCommand(command, superCommand, service);
		super.addHandler(command);
	}

	// AbstractGuiController interface ----------------------------------------

	@Override
	protected ControllerMetadata<R, O> buildMetadata(final Class<?> clazz) {
		assert clazz != null;

		ControllerMetadata<R, O> result;
		String realmName, objectName;

		result = new ControllerMetadata<R, O>(clazz);
		assert result.getObjectType() instanceof Class : //
			String.format("GUI controller '%s' can't be instantiated with generic type '%s'", clazz.getName(), result.getObjectType().getTypeName());

		realmName = result.getRealmName();
		realmName = ReflectionHelper.computeKebabName(realmName);
		objectName = result.getObjectName();
		objectName = ReflectionHelper.computeKebabName(objectName);

		result.setListView(String.format("%s/%s/list", realmName, objectName));
		result.setFormView(String.format("%s/%s/form", realmName, objectName));

		result.setRequestPath(String.format("/%s/%s/", realmName, objectName));

		return result;
	}

	@Override
	protected RequestMappingInfo buildMappingInfo(final String command) {
		assert !StringHelper.isBlank(command);

		RequestMappingInfo result;
		String path;

		path = String.format("%s%s", super.getMetadata().getRequestPath(), command);
		result = RequestMappingInfo. //
			paths(path). //
			methods(RequestMethod.GET, RequestMethod.POST). //
			//consumes(MediaType.APPLICATION_FORM_URLENCODED_VALUE). //
			produces(MediaType.TEXT_HTML_VALUE). //
			build();

		return result;
	}

	@Override
	protected Method buildHandler() {
		Method result;

		try {
			result = AbstractGuiController.class.getMethod("guiHandler", HttpServletRequest.class, HttpServletResponse.class);
		} catch (Throwable oops) {
			throw new PassThroughException(oops);
		}

		return result;
	}

	@GuiResponse
	public Object guiHandler(final HttpServletRequest httpServletRequest, final HttpServletResponse httpServletResponse) {
		assert httpServletRequest != null;
		assert httpServletResponse != null;

		Object result;

		result = super.handleRequest(httpServletRequest, httpServletResponse);

		return result;
	}

	@Override
	protected void redirect(final AbstractService<R, O> service) {
		assert service != null;

		String view, command, superCommand;
		String method;

		view = null;
		command = service.getRequest().getCommand();
		superCommand = super.getCommandManager().getSuperCommand(command);
		method = service.getRequest().getMethod();

		if (service.getResponse().getOops() != null)
			view = "master/panic";
		else if (method.equals("GET")) {
			if (StringHelper.anyOf(superCommand, "list|fetch"))
				view = super.getMetadata().getListView();
			else if (StringHelper.anyOf(superCommand, "show|create|update|delete|perform"))
				view = super.getMetadata().getFormView();
			else
				assert false;
		} else {
			assert method.equals("POST");
			if (superCommand.equals("perform") || service.getBuffer().getErrors().hasErrors())
				view = super.getMetadata().getFormView();
			else if (StringHelper.anyOf(superCommand, "create|update|delete"))
				view = "master/referrer";
			else
				assert false : String.format("Command '%s' does not support method '%s'.", command, method);
		}
		assert view != null;

		service.getResponse().setView(view);
	}

	@Override
	protected Object buildResult(final AbstractService<R, O> service) {
		assert service != null;

		ModelAndView result;
		Throwable oops;
		String viewName, viewTitle;
		boolean isVirtualView;

		result = new ModelAndView();
		oops = service.getResponse().getOops();
		if (oops != null) {
			viewName = "master/panic";
			isVirtualView = false;
			result.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
			result.setViewName(viewName);
			result.addObject("_oops", oops);
		} else {
			result.setStatus(HttpStatus.OK);
			result.setViewName(service.getResponse().getView());
			viewName = result.getViewName();
			isVirtualView = viewName != null && StringHelper.startsWith(viewName, "redirect:|forward:", true);
		}

		if (!isVirtualView) {
			this.transferUserData(service, result);
			this.transferErrors(service, result);

			result.addObject("_command", service.getRequest().getCommand());
			result.addObject("_method", service.getRequest().getMethod());
			result.addObject("_view", result.getViewName());
			result.addObject("_server_moment", MomentHelper.getCurrentMoment());

			result.addObject("$request", service.getRequest());
			result.addObject("$buffer", service.getBuffer());
			result.addObject("$response", service.getResponse());

			if (!result.getModel().containsKey("_view_title")) {
				viewTitle = String.format("%s.title", result.getViewName().replace("/", ".")); // NOSONAR
				result.addObject("_view_title", viewTitle);
			}
		}

		return result;
	}

	// Ancillary methods ------------------------------------------------------

	protected void transferUserData(final AbstractService<R, O> service, final ModelAndView target) {
		assert service != null;
		assert target != null;

		String command;
		Map<String, Object> data;
		Dataset dataset;

		command = service.getRequest().getCommand();
		data = this.getUserData(service, command);
		this.transferMap(target, data);
		dataset = service.getResponse().getData();
		target.addObject("$number$data", dataset.size());
	}

	protected Map<String, Object> getUserData(final AbstractService<R, O> service, final String command) {
		assert service != null;
		assert !StringHelper.isBlank(command);

		Map<String, Object> result;
		Collection<Entry<String, Object>> globals;
		Dataset dataset;
		boolean isListingCommand, mustIndex;
		int index;

		result = new LinkedHashMap<String, Object>();

		globals = service.getResponse().getGlobalEntries();
		for (final Entry<String, Object> global : globals) {
			String key;
			Object object;

			key = global.getKey();
			object = global.getValue();
			result.put(key, object);
		}

		dataset = service.getResponse().getData();
		isListingCommand = super.getCommandManager().isOfType(command, "list");
		mustIndex = dataset.size() >= 2 || isListingCommand;
		index = 0;
		for (final Object datasets : dataset.values()) {
			assert ReflectionHelper.isAssignable(Dataset.class, datasets) : //
				String.format("Your response data contains datum '%s' of type '%s', but it must be of type '%s'.", datasets.toString(), datasets.getClass().getName(), Dataset.class.getName());
			for (final Entry<String, Object> entry : ((Dataset) datasets).entrySet()) {
				String attribute;

				if (mustIndex)
					attribute = String.format("%s[%s]", entry.getKey(), index);
				else
					attribute = String.format("%s", entry.getKey());
				result.put(attribute, entry.getValue());
			}
			index++;
		}

		return result;
	}

	protected void transferErrors(final AbstractService<R, O> service, final ModelAndView target) {
		assert service != null;
		assert target != null;

		Map<String, Object> errors;

		errors = this.getUserErrors(service);
		this.transferMap(target, errors);
	}

	protected Map<String, Object> getUserErrors(final AbstractService<R, O> service) {
		assert service != null;

		Map<String, Object> result;
		Errors errors;

		result = new LinkedHashMap<String, Object>();
		errors = service.getBuffer().getErrors();
		for (final Entry<String, List<String>> entry : errors) {
			String name;
			List<String> messages;
			String text;

			name = String.format("%s$error", entry.getKey());
			messages = entry.getValue();
			text = StringHelper.toString(messages, "", ". ", ".");
			result.put(name, text);
		}

		return result;
	}

	protected void transferMap(final ModelAndView target, final Map<String, Object> source) {
		assert target != null;
		assert source != null;

		for (final Entry<String, Object> entry : source.entrySet()) {
			String key;
			Object object;

			key = entry.getKey();
			object = entry.getValue();
			target.addObject(key, object);
			target.addObject(key, entry.getValue());
		}
	}

}
