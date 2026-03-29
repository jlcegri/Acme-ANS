/*
 * AbstractRestController.java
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
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.hibernate.internal.util.StringHelper;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;

import acme.client.components.basis.AbstractObject;
import acme.client.components.basis.AbstractRealm;
import acme.client.components.models.Dataset;
import acme.client.components.models.Errors;
import acme.client.services.AbstractRestService;
import acme.client.services.AbstractService;
import acme.internals.components.exceptions.PassThroughException;
import acme.internals.controllers.ControllerMetadata;
import acme.internals.controllers.RestResponse;
import acme.internals.helpers.JsonHelper;
import acme.internals.helpers.ReflectionHelper;

@RestController
public abstract class AbstractRestController<R extends AbstractRealm, O extends AbstractObject> extends AbstractController<R, O> {

	// Command management -----------------------------------------------------

	protected void addBasicCommand(final String command, final AbstractRestService<R, O> service) {
		assert !StringHelper.isBlank(command) && !this.isCommandRegistered(command) && this.isCommandBasic(command);
		assert service != null;

		super.addBasicCommand(command, service);
		super.addHandler(command);
	}

	protected void addCustomCommand(final String command, final String superCommand, final AbstractRestService<R, O> service) {
		assert !StringHelper.isBlank(command) && !this.isCommandRegistered(command) && !this.isCommandBasic(command);
		assert !StringHelper.isBlank(superCommand) && this.isCommandBasic(superCommand);
		assert service != null;

		super.addCustomCommand(command, superCommand, service);
		super.addHandler(command);
	}

	// AbstractRestController interface ---------------------------------------

	@Override
	protected ControllerMetadata<R, O> buildMetadata(final Class<?> clazz) {
		assert clazz != null;

		ControllerMetadata<R, O> result;
		String realmName, objectName;
		Type objectType;
		Type[] types;

		result = new ControllerMetadata<R, O>(clazz);

		realmName = result.getRealmName();
		realmName = ReflectionHelper.computeKebabName(realmName);

		objectType = result.getObjectType();
		if (objectType instanceof Class)
			objectName = ((Class<?>) objectType).getSimpleName();
		else {
			assert objectType instanceof ParameterizedType;
			types = ReflectionHelper.findTypeArguments(objectType);
			assert types.length == 1 && types[0] instanceof Class;
			objectName = ReflectionHelper.getRawClazz(types[0]).getSimpleName();
		}
		objectName = ReflectionHelper.computeKebabName(objectName);

		result.setListView(null);
		result.setFormView(null);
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
			produces(MediaType.APPLICATION_JSON_VALUE). //
			build();

		return result;
	}

	@Override
	protected Method buildHandler() {
		Method result;

		try {
			result = AbstractRestController.class.getMethod("restHandler", HttpServletRequest.class, HttpServletResponse.class);
		} catch (Throwable oops) {
			throw new PassThroughException(oops);
		}

		return result;
	}

	@RestResponse
	public Object restHandler(final HttpServletRequest httpServletRequest, final HttpServletResponse httpServletResponse) {
		assert httpServletRequest != null;
		assert httpServletResponse != null;

		Object result;

		result = super.handleRequest(httpServletRequest, httpServletResponse);

		return result;
	}

	@Override
	protected void redirect(final AbstractService<R, O> service) {
		;
	}

	@Override
	protected Object buildResult(final AbstractService<R, O> service) {
		assert service != null;

		Object result;
		Throwable oops;
		Errors errors;
		Object object;
		Dataset dataset;

		oops = service.getResponse().getOops();
		errors = service.getResponse().getErrors();

		if (oops != null)
			object = oops;
		else if (errors.hasErrors())
			object = service.getResponse().getErrors();
		else {
			dataset = service.getResponse().getData();
			if (dataset.isEmpty())
				object = Collections.emptyList();
			else if (dataset.size() == 1)
				object = dataset.values().iterator().next();
			else
				object = dataset.values();
		}

		result = JsonHelper.convert(object);

		return result;
	}

}
