/*
 * AbstractService.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.client.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.lang3.NotImplementedException;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import acme.client.components.basis.AbstractEntity;
import acme.client.components.basis.AbstractObject;
import acme.client.components.basis.AbstractRealm;
import acme.client.components.models.Buffer;
import acme.client.components.models.Dataset;
import acme.client.components.models.Errors;
import acme.client.components.models.Request;
import acme.client.components.models.Response;
import acme.client.helpers.ConversionHelper;
import acme.client.helpers.StringHelper;
import acme.internals.helpers.BinderHelper;
import acme.internals.helpers.ReflectionHelper;

@Service
public abstract class AbstractService<R extends AbstractRealm, O extends AbstractObject> {

	// Internal state ---------------------------------------------------------

	private ThreadLocal<Request>	requests;
	private ThreadLocal<Buffer>		buffers;
	private ThreadLocal<Response>	responses;

	// Constructors -----------------------------------------------------------


	protected AbstractService() {
		this.requests = new ThreadLocal<Request>();
		this.buffers = new ThreadLocal<Buffer>();
		this.responses = new ThreadLocal<Response>();
	}

	public void initialise(final Request request, final Buffer buffer, final Response response) {
		assert request != null;
		assert buffer != null;
		assert response != null;

		this.requests.set(request);
		this.buffers.set(buffer);
		this.responses.set(response);
	}

	public void finalise() {
		this.requests.remove();
		this.buffers.remove();
		this.responses.remove();
	}

	// Properties -------------------------------------------------------------

	public Request getRequest() {
		Request result;

		result = this.requests.get();
		assert result != null;

		return result;
	}

	public Buffer getBuffer() {
		Buffer result;

		result = this.buffers.get();
		assert result != null;

		return result;
	}

	public Response getResponse() {
		Response result;

		result = this.responses.get();
		assert result != null;

		return result;
	}

	// Hook methods -----------------------------------------------------------

	public void authorise() {
		throw new NotImplementedException();
	}

	public void load() {
		throw new NotImplementedException();
	}

	public void bind(final O object) {
		assert object != null;

		throw new NotImplementedException();
	}

	public void bind(final Collection<O> objects) {
		assert objects != null;
	}

	public void validate(final O object) {
		assert object != null;

		throw new NotImplementedException();
	}

	public void validate(final Collection<O> objects) {
		assert objects != null;
	}

	public void perform(final O object) {
		assert object != null;

		throw new NotImplementedException();
	}

	public void perform(final Collection<O> objects) {
		assert objects != null;
	}

	public void unbind(final O object) {
		assert object != null;

		throw new NotImplementedException();
	}

	public void unbind(final Collection<O> objects) {
		assert objects != null;
	}

	public void onSuccess() {
	}

	public void onFailure() {
	}

	// Utility methods --------------------------------------------------------

	protected void state(final boolean condition, final String property, final String code, final Object... arguments) {
		assert !StringHelper.isBlank(property);
		assert !StringHelper.isBlank(code);
		assert arguments != null;

		Errors errors;

		errors = this.getBuffer().getGlobal("$errors", Errors.class);
		errors.state(this.getRequest(), condition, property, code, arguments);
	}

	protected <T> Pair<T, Errors> instantiateObject(final Class<T> clazz) {
		Pair<T, Errors> result;
		T object;
		Errors errors;

		object = ReflectionHelper.instantiateClazz(clazz);
		errors = new Errors();
		BinderHelper.bind(object, this.getRequest().getData(), errors);

		result = Pair.of(object, errors);

		return result;
	}

	protected void bindObject(final O object, final String... properties) {
		assert object != null;
		assert !StringHelper.someBlank(properties);

		Dataset rawDataset, filteredDataset;
		Errors errors;
		String[] inclusions;

		rawDataset = this.getRequest().getData();
		errors = this.getBuffer().getGlobal("$errors", Errors.class);
		inclusions = AbstractService.buildInclusions(object, properties);
		filteredDataset = rawDataset.filterIn(inclusions);
		BinderHelper.bind(object, filteredDataset, errors);
	}

	protected Dataset unbindObject(final O object, final String... properties) {
		assert object != null;
		assert !StringHelper.someBlank(properties);

		Dataset result;
		Errors errors;
		String[] inclusions;
		Dataset source;

		result = new Dataset();
		errors = this.getBuffer().getErrors();
		inclusions = AbstractService.buildInclusions(object, properties);
		source = this.getRequest().getData();
		BinderHelper.unbind(object, errors, source, result, inclusions);

		return result;
	}

	protected void addPayload(final Dataset dataset, final O object, final String... properties) {
		assert dataset != null;
		assert object != null;
		assert !StringHelper.someBlank(properties);

		String currentPayload;
		Dataset newPayload;
		StringBuilder builder;
		String comma, text;
		String[] inclusions;

		currentPayload = (String) dataset.getOrDefault("payload", "");
		builder = new StringBuilder();
		builder.append(currentPayload);
		comma = StringHelper.isBlank(currentPayload) ? "" : "|";
		inclusions = AbstractService.buildInclusions(object, properties);
		newPayload = new Dataset();
		BinderHelper.unbind(object, null, null, newPayload, inclusions);
		for (Entry<String, Object> entry : newPayload.entrySet()) {
			String key;
			Object value;

			key = entry.getKey();
			value = entry.getValue();
			if (!StringHelper.anyOf(key, "id|version")) {
				text = ConversionHelper.convert(value, String.class);
				builder.append(comma);
				builder.append(text);
				comma = "|";
			}
		}
		dataset.put("payload", builder.toString());
	}

	// Ancillary methods ------------------------------------------------------

	private static String[] buildInclusions(final Object object, final String... properties) {
		assert object != null;
		assert !StringHelper.someBlank(properties);

		String[] result;
		List<String> buffer;

		buffer = new ArrayList<String>(Arrays.asList(properties));
		if (object instanceof AbstractEntity) {
			if (!buffer.contains("id"))
				buffer.add("id");
			if (!buffer.contains("version"))
				buffer.add("version");
		}

		result = buffer.toArray(new String[0]);

		return result;
	}

}
