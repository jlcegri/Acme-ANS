/*
 * DataInvocationHandler.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.components.beans;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

import acme.client.helpers.CollectionHelper;
import acme.client.helpers.StringHelper;

public class DataInvocationHandler implements InvocationHandler {

	// Internal state ---------------------------------------------------------

	private Map<String, Object> values;

	// Constructors -----------------------------------------------------------


	public DataInvocationHandler(final Object[] values) {
		assert values != null && values.length >= 1;

		this.values = CollectionHelper.mapOf(String.class, Object.class, values);
	}

	// InvocationHandler interface --------------------------------------------

	@Override
	public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
		assert proxy != null;
		assert method != null;
		// HINT: args can be null

		Object result;
		String fieldName, methodName;

		methodName = method.getName();
		if (this.values.containsKey(methodName))
			result = this.values.get(methodName);
		else if (methodName.startsWith("get") && methodName.length() >= 4) {
			fieldName = StringHelper.smallInitial(methodName.substring(4));
			result = this.values.get(fieldName);
		} else if (methodName.startsWith("set") && methodName.length() >= 4) {
			assert args.length == 1;
			fieldName = StringHelper.smallInitial(methodName.substring(4));
			this.values.put(fieldName, args[0]);
			result = null;
		} else
			throw new UnsupportedOperationException(methodName);

		return result;
	}

}
