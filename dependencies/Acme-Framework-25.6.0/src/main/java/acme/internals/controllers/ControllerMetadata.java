/*
 * ControllerMetadata.java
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

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import acme.client.components.basis.AbstractObject;
import acme.client.components.basis.AbstractRealm;
import acme.internals.helpers.ReflectionHelper;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ControllerMetadata<R extends AbstractRealm, O extends AbstractObject> {

	// Constructors -----------------------------------------------------------

	@SuppressWarnings("unchecked")
	public ControllerMetadata(final Class<?> controllerClazz) {
		assert controllerClazz != null;

		String template;
		Type[] controllerTypes, objectTypes;

		template = String.format("Can't instantiate '%s' with type '%s'", controllerClazz.getName(), "%s");
		controllerTypes = ReflectionHelper.findTypeArguments(controllerClazz);
		assert controllerTypes.length == 2;
		assert controllerTypes[0] instanceof Class : String.format(template, controllerTypes[0].getTypeName());
		assert controllerTypes[1] instanceof Class || controllerTypes[1] instanceof ParameterizedType : String.format(template, controllerTypes[1].getTypeName());
		if (controllerTypes[1] instanceof ParameterizedType) {
			objectTypes = ((ParameterizedType) controllerTypes[1]).getActualTypeArguments();
			assert objectTypes.length <= 1 : String.format(template, controllerTypes[1].getTypeName());
			assert objectTypes.length == 0 || objectTypes[0] instanceof Class : String.format(template, controllerTypes[1].getTypeName());
		}

		this.realmClazz = (Class<R>) controllerTypes[0];
		this.realmName = this.realmClazz.getSimpleName();

		this.objectType = controllerTypes[1];
		this.objectName = ReflectionHelper.getRawClazz(this.objectType).getSimpleName();
	}

	// Properties -------------------------------------------------------------


	private Class<R>	realmClazz;

	private String		realmName;

	private Type		objectType;

	private String		objectName;

	private String		listView;

	private String		formView;

	private String		requestPath;

}
