/*
 * AbstractController.java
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
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.function.Consumer;

import javax.persistence.EntityManager;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.hibernate.engine.spi.EntityEntry;
import org.hibernate.engine.spi.SessionImplementor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import acme.client.components.basis.AbstractObject;
import acme.client.components.basis.AbstractRealm;
import acme.client.components.models.Buffer;
import acme.client.components.models.Dataset;
import acme.client.components.models.Errors;
import acme.client.components.models.Request;
import acme.client.components.models.Response;
import acme.client.components.principals.Any;
import acme.client.components.principals.Authenticated;
import acme.client.helpers.Assert;
import acme.client.helpers.MomentHelper;
import acme.client.helpers.PropertyHelper;
import acme.client.helpers.SpringHelper;
import acme.client.helpers.StringHelper;
import acme.client.services.AbstractService;
import acme.internals.components.database.DatabaseManager;
import acme.internals.components.exceptions.PassThroughException;
import acme.internals.controllers.CommandManager;
import acme.internals.controllers.ControllerMetadata;
import acme.internals.helpers.ErrorsHelper;
import acme.internals.helpers.ReflectionHelper;
import acme.internals.helpers.ServletHelper;
import acme.internals.services.PanicService;
import lombok.CustomLog;

@GuiController
@CustomLog
public abstract class AbstractController<R extends AbstractRealm, O extends AbstractObject> {

	// Internal state ---------------------------------------------------------

	private ControllerMetadata<R, O>		metadata;

	private CommandManager<R, O>			commandManager;

	@Autowired
	private PanicService<R, O>				panicService;

	@Autowired
	private DatabaseManager					databaseManager;

	@Autowired
	private RequestMappingHandlerMapping	handlerMapper;

	// Constructors -----------------------------------------------------------


	protected AbstractController() {
		this.metadata = this.buildMetadata(this.getClass());
		this.commandManager = new CommandManager<R, O>();
	}

	// Hook methods -----------------------------------------------------------

	protected abstract ControllerMetadata<R, O> buildMetadata(final Class<?> clazz);

	protected abstract RequestMappingInfo buildMappingInfo(final String command);

	protected abstract Method buildHandler();

	protected abstract void redirect(final AbstractService<R, O> service);

	protected abstract Object buildResult(final AbstractService<R, O> service);

	// Properties -------------------------------------------------------------

	protected ControllerMetadata<R, O> getMetadata() {
		return this.metadata;
	}

	protected CommandManager<R, O> getCommandManager() {
		return this.commandManager;
	}

	// Command management -----------------------------------------------------

	protected void addBasicCommand(final String command, final AbstractService<R, O> service) {
		assert !StringHelper.isBlank(command) && !this.isCommandRegistered(command) && this.isCommandBasic(command);
		assert service != null;

		this.commandManager.addBasicCommand(command, service);
	}

	protected void addCustomCommand(final String command, final String superCommand, final AbstractService<R, O> service) {
		assert !StringHelper.isBlank(command) && !this.isCommandRegistered(command) && !this.isCommandBasic(command);
		assert !StringHelper.isBlank(superCommand) && this.isCommandBasic(superCommand);
		assert service != null;

		this.commandManager.addCustomCommand(command, superCommand, service);
	}

	protected boolean isCommandRegistered(final String command) {
		assert !StringHelper.isBlank(command);

		boolean result;

		result = this.commandManager.isRegistered(command);

		return result;
	}

	protected boolean isCommandBasic(final String command) {
		assert !StringHelper.isBlank(command);

		boolean result;

		result = this.commandManager.isBasic(command);

		return result;
	}

	// Ancillary methods ------------------------------------------------------

	protected void addHandler(final String command) {
		assert !StringHelper.isBlank(command) && this.commandManager.isRegistered(command);

		Method handler;
		RequestMappingInfo mappingInfo;

		try {
			mappingInfo = this.buildMappingInfo(command);
			handler = this.buildHandler();
			this.handlerMapper.registerMapping(mappingInfo, this, handler);
			AbstractController.logger.debug("Registering handler for {}", mappingInfo);
		} catch (final Throwable oops) {
			throw new PassThroughException(oops);
		}
	}

	protected Object handleRequest(final HttpServletRequest httpServletRequest, final HttpServletResponse httpServletResponse) {
		assert httpServletRequest != null;
		assert httpServletResponse != null;

		Object result;
		String method, command;
		Locale locale;
		AbstractService<R, O> service;

		// HINT: let us initialise some variables.

		result = null;
		method = null;
		command = null;
		service = null;

		try {
			// HINT: get some stuff from the servlet.

			method = ServletHelper.getRequestMethod(httpServletRequest);
			command = ServletHelper.getFeatureCommand(httpServletRequest);

			// HINT: let us initialise the service.

			service = this.prepareService(httpServletRequest, httpServletResponse);
			locale = service.getRequest().getLocale();
			Assert.state(StringHelper.anyOf(method, "GET|POST"), locale, "acme.default.error.endpoint-unavailable");
			Assert.state(!(service instanceof PanicService), locale, "acme.default.error.endpoint-unavailable");

			// HINT: let us make sure that the principal has the appropriate role.

			if (this.metadata.getRealmClazz().equals(Any.class))
				;
			else if (this.metadata.getRealmClazz().equals(Authenticated.class))
				Assert.state(service.getRequest().getPrincipal().isAuthenticated(), locale, "acme.default.error.not-authorised");
			else
				Assert.state(service.getRequest().getPrincipal().hasRealmOfType(this.metadata.getRealmClazz()), locale, "acme.default.error.not-authorised");
			service.getRequest().getPrincipal().setActiveRealmOfType(this.metadata.getRealmClazz());

			// HINT: let us start a new transaction.

			this.databaseManager.startTransaction();

			// HINT: let us request authorisation from the service.

			service.authorise();
			Assert.state(service.getResponse().isAuthorised(), locale, "acme.default.error.not-authorised");

			// HINT: let us dispatch the request building on the HTTP method used.

			if (service.getRequest().getMethod().equals("GET")) {
				service.load();
				this.apply(service, service::unbind, service::unbind);
			} else {
				assert service.getRequest().getMethod().equals("POST");
				service.load();
				this.detachPersistenceContext(); // HINT: prevent J2EE from trying to flush dirty objects when not appropriate!
				this.apply(service, service::bind, service::bind);
				if (!this.commandManager.getSuperCommand(service.getRequest().getCommand()).equals("delete"))
					this.validate(service);
				this.apply(service, service::validate, service::validate);
				if (!service.getBuffer().getErrors().hasErrors())
					this.apply(service, service::perform, service::perform);
				if (this.commandManager.getSuperCommand(command).equals("perform") || service.getBuffer().getErrors().hasErrors())
					this.apply(service, service::unbind, service::unbind);
			}

			// HINT: let us find the appropriate view if required

			this.redirect(service);

			// HINT: let us commit or roll the transaction back depending on whether there are errors or not in the response.

			if (!service.getBuffer().getErrors().hasErrors())
				this.databaseManager.commitTransaction();
			else
				this.databaseManager.rollbackTransaction();

			// HINT: let us finalise the workflow depending on whether there are errors or not in the response.

			this.databaseManager.startTransaction();
			if (!service.getBuffer().getErrors().hasErrors())
				service.onSuccess();
			else
				service.onFailure();
			this.databaseManager.commitTransaction();
		} catch (final Throwable oops) {
			// HINT: let us try to roll the active transaction back, if any.

			try {
				if (this.databaseManager.isTransactionActive())
					this.databaseManager.rollbackTransaction();
			} catch (final Throwable ouch) {
				;
			}

			// HINT: let us try to notify the service of the failure.

			try {
				assert service != null;
				this.databaseManager.startTransaction();
				service.getResponse().setOops(oops);
				service.onFailure();
				this.databaseManager.commitTransaction();
			} catch (final Throwable ouch) {
				;
			}
		} finally {
			// HINT: let us build the resulting model-and-view object, if possible.

			assert command != null && service != null;
			result = this.buildResult(service);

			// HINT: and let us finalise the service.

			service.finalise();
		}

		// HINT: let us update the clock, if necessary.

		if (MomentHelper.isSimulatedClock()) {
			String value;
			long time;

			value = PropertyHelper.getRequiredProperty("acme.runtime.servicing-time", String.class);
			assert value.matches("\\d+") : "acme.runtime.servicing-time must be a natural number!";
			time = Integer.valueOf(value);
			assert time >= 0 : "acme.runtime.servicing-time must be zero or positive!";
			MomentHelper.tick(time, ChronoUnit.SECONDS);
		}

		// HINT: check that there is a result.

		assert result != null;

		// HINT: finally, let us return a result to the servlet.

		return result;
	}

	protected AbstractService<R, O> prepareService(final HttpServletRequest httpServletRequest, final HttpServletResponse httpServletResponse) {
		assert httpServletRequest != null;
		assert httpServletResponse != null;

		AbstractService<R, O> result;
		Request request;
		Buffer buffer;
		Response response;
		String command;

		request = Request.from(httpServletRequest);
		buffer = new Buffer();
		response = Response.from(httpServletResponse);

		command = request.getCommand();

		if (this.commandManager.isRegistered(command))
			result = this.commandManager.getService(command);
		else
			result = this.panicService;

		result.initialise(request, buffer, response);

		return result;
	}

	@SuppressWarnings("unchecked")
	protected void apply(final AbstractService<R, O> service, final Consumer<O> objectMethod, final Consumer<Collection<O>> collectionMethod) {
		assert service != null;
		assert objectMethod != null;
		assert collectionMethod != null;

		Collection<?> objects;
		Class<?> rawObjectclazz;

		objects = service.getBuffer().getData().values();

		for (final Object object : objects) {
			rawObjectclazz = ReflectionHelper.getRawClazz(this.metadata.getObjectType());
			assert ReflectionHelper.isAssignable(rawObjectclazz, object) : //
				String.format("Object '%s' has type '%s', but '%s' was expected.", object.toString(), object.getClass().getName(), rawObjectclazz.getName());
			objectMethod.accept((O) object);
		}

		// HINT: the assert in the previous loop guarantees that the following 
		// HINT+ type cast is safe.
		collectionMethod.accept((Collection<O>) objects);
	}

	protected void validate(final AbstractService<R, O> service) {
		assert service != null;

		Dataset data;
		Errors errors;
		Validator validator;

		data = service.getBuffer().getData();
		errors = service.getBuffer().getErrors();
		validator = SpringHelper.getValidator();

		for (final Object datum : data.values()) {
			String key;
			BeanPropertyBindingResult bindingResult;

			key = StringHelper.toIdentity(datum);
			bindingResult = new BeanPropertyBindingResult(datum, key);
			validator.validate(datum, bindingResult);
			ErrorsHelper.transferErrors(bindingResult, errors);
		}
	}

	protected void detachPersistenceContext() {
		EntityManager entityManager;
		SessionImplementor session;
		org.hibernate.engine.spi.PersistenceContext context;
		Entry<Object, EntityEntry>[] entries;
		Object entity;

		entityManager = SpringHelper.getEntityManager();
		session = entityManager.unwrap(SessionImplementor.class);
		context = session.getPersistenceContext();
		entries = context.reentrantSafeEntityEntries();

		for (final Entry<Object, EntityEntry> entry : entries) {
			entity = entry.getKey();
			entityManager.detach(entity);
			// HINT: It'd be great if we could autowire the entities here, 
			// HINT+ but it doesn't work.   
			// SpringHelper.autowire(entity);
		}
	}

}
