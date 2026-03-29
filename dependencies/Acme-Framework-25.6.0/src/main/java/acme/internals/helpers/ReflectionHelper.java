/*
 * ReflectionHelper.java
 *
 * Copyright (C) 2012-2025 Rafael Corchuelo.
 *
 * In keeping with the traditional purpose of furthering education and research, it is
 * the policy of the copyright owner to permit non-commercial use and redistribution of
 * this software. It has been tested carefully, but it is not guaranteed for any particular
 * purposes. The copyright owner does not offer any warranties or representations, nor do
 * they accept any liabilities with respect to them.
 */

package acme.internals.helpers;

import java.beans.PropertyDescriptor;
import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Embeddable;
import javax.persistence.Entity;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.DirectFieldAccessor;
import org.springframework.beans.NotWritablePropertyException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.core.type.filter.AssignableTypeFilter;

import acme.client.components.basis.AbstractDatatype;
import acme.client.components.basis.AbstractEntity;
import acme.client.components.basis.AbstractSquad;
import acme.client.helpers.SpringHelper;
import acme.client.helpers.StringHelper;
import acme.internals.components.beans.DataInvocationHandler;
import acme.internals.components.beans.LocalisedBeanFieldWrapper;
import acme.internals.components.beans.LocalisedBeanPropertyWrapper;

public abstract class ReflectionHelper {

	// Internal state ---------------------------------------------------------

	private static Map<Class<? extends Annotation>, Map<String, Class<?>>> cache;

	static {
		ReflectionHelper.cache = new LinkedHashMap<Class<? extends Annotation>, Map<String, Class<?>>>();
	}

	// Constructors -----------------------------------------------------------


	protected ReflectionHelper() {
	}

	// Instantiation methods --------------------------------------------------

	public static <T> T instantiateClazz(final Class<T> clazz) {
		assert clazz != null;

		T result;

		result = BeanUtils.instantiateClass(clazz);

		return result;
	}

	public static <T> T instantiateClazz(final String clazzName, final Class<T> base) {
		assert !StringHelper.isBlank(clazzName);
		// HINT: base can be null
		assert ReflectionHelper.existsClass(clazzName, base);

		T result;
		Class<T> clazz;

		clazz = ReflectionHelper.getClass(clazzName, base);
		assert clazz != null;
		result = BeanUtils.instantiateClass(clazz);

		return result;
	}

	@SuppressWarnings("unchecked")
	public static <T> T instantiateDataInterface(final Class<T> clazz, final Object[] values) {
		assert clazz != null && clazz.isInterface();
		assert values != null;

		T result;
		InvocationHandler handler;
		Class<?>[] proto;

		handler = new DataInvocationHandler(values);
		proto = new Class<?>[] {
			clazz
		};
		result = (T) Proxy.newProxyInstance(clazz.getClassLoader(), proto, handler);

		return result;
	}

	// Type-checker methods ---------------------------------------------------

	public static boolean isPrimitive(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> clazz;

		clazz = ReflectionHelper.getEffectiveClass(object);
		result = clazz == null || //
			String.class.isAssignableFrom(clazz) || //
			Number.class.isAssignableFrom(clazz) || //
			Character.class.isAssignableFrom(clazz) || //
			Boolean.class.isAssignableFrom(clazz) || //
			java.util.Date.class.isAssignableFrom(clazz);

		return result;
	}

	public static boolean isObjectArray(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> rootClazz, componentClazz;

		if (object == null)
			result = false;
		else {
			rootClazz = ReflectionHelper.getEffectiveClass(object);
			componentClazz = rootClazz.getComponentType();
			result = rootClazz.getName().startsWith("[L") && !ReflectionHelper.isPrimitive(componentClazz);
		}

		return result;
	}

	public static boolean isPrimitiveArray(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> rootClazz, componentClazz;

		if (object == null)
			result = false;
		else {
			rootClazz = ReflectionHelper.getEffectiveClass(object);
			componentClazz = rootClazz.getComponentType();
			result = rootClazz.getName().startsWith("[") && ReflectionHelper.isPrimitive(componentClazz);
		}

		return result;
	}

	public static boolean isArray(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> rootClazz;

		if (object == null)
			result = false;
		else {
			rootClazz = ReflectionHelper.getEffectiveClass(object);
			result = rootClazz.getName().startsWith("[");
		}

		return result;
	}

	public static boolean isEnum(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> clazz;

		if (object == null)
			result = false;
		else {
			clazz = ReflectionHelper.getEffectiveClass(object);
			result = Enum.class.isAssignableFrom(clazz);
		}

		return result;
	}

	public static boolean isCollection(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> clazz;

		if (object == null)
			result = false;
		else {
			clazz = ReflectionHelper.getEffectiveClass(object);
			result = Collection.class.isAssignableFrom(clazz);
		}

		return result;
	}

	public static boolean isMap(final Object object) {
		// HINT: object can be null

		boolean result;
		Class<?> clazz;

		if (object == null)
			result = false;
		else {
			clazz = ReflectionHelper.getEffectiveClass(object);
			result = Map.class.isAssignableFrom(clazz);
		}

		return result;
	}

	// Interface-instropection methods ----------------------------------------

	public static List<Class<?>> getInterfaces(final Class<?> clazz) {
		assert clazz != null;

		List<Class<?>> result;
		Class<?>[] interfaces;

		interfaces = clazz.getInterfaces();
		result = Arrays.asList(interfaces);

		return result;
	}

	// Field-instropection methods --------------------------------------------

	public static List<Field> getDeclaredFields(final Class<?> clazz, final Object object, final boolean omitInstrumented) {
		assert clazz != null;
		// HINT: object can be null

		List<Field> result;
		Field[] fields;

		result = new ArrayList<Field>();
		fields = clazz.getDeclaredFields();
		for (final Field field : fields) {
			String name;

			name = field.getName();

			if (field.trySetAccessible() || Modifier.isPublic(field.getModifiers()))
				if (!omitInstrumented || !name.equals("serialVersionUID") && !name.equals("logger")) // NOSONAR
					result.add(field);
		}

		return result;
	}

	public static boolean isFieldReadable(final Object target, final String field) {
		assert target != null;
		assert !StringHelper.isBlank(field);

		boolean result;
		DirectFieldAccessor wrapper;

		wrapper = new LocalisedBeanFieldWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.isReadableProperty(field);

		return result;
	}

	public static boolean isFieldWritable(final Object target, final String field) {
		assert target != null;
		assert !StringHelper.isBlank(field);

		boolean result;
		DirectFieldAccessor wrapper;

		wrapper = new LocalisedBeanFieldWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.isWritableProperty(field);

		return result;
	}

	// Field read-write methods -----------------------------------------------

	public static Object readField(final Object target, final String field) {
		assert target != null;
		assert !StringHelper.isBlank(field) && ReflectionHelper.isFieldReadable(target, field);

		Object result;
		LocalisedBeanFieldWrapper wrapper;

		wrapper = new LocalisedBeanFieldWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.getPropertyValue(field);

		return result;
	}

	public static void writeField(final Object target, final String field, final Object object) {
		assert target != null;
		assert !StringHelper.isBlank(field) && ReflectionHelper.isFieldWritable(target, field);
		// HINT: object can be null

		String realProperty;
		LocalisedBeanFieldWrapper wrapper;
		ConversionService conversionService;

		if (field.startsWith("GET") || field.startsWith("set"))
			realProperty = field.substring(3);
		else if (field.startsWith("is"))
			realProperty = field.substring(2);
		else
			realProperty = field;
		assert !StringHelper.isBlank(realProperty);
		realProperty = StringHelper.smallInitial(realProperty);

		conversionService = SpringHelper.getConversionService();

		wrapper = new LocalisedBeanFieldWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		wrapper.setConversionService(conversionService);
		try {
			wrapper.setPropertyValue(realProperty, object);
		} catch (final NotWritablePropertyException oops) {
			wrapper.setPropertyValue(field, object);
		}
	}

	// Property-introspection methods -----------------------------------------

	public static Map<String, TypeDescriptor> getProperties(final Object target) {
		assert target != null && !(target instanceof TypeDescriptor);

		Map<String, TypeDescriptor> result;

		result = ReflectionHelper.getProperties(target, false);

		return result;
	}

	public static Map<String, TypeDescriptor> getProperties(final Object target, final boolean kebabNames) {
		assert target != null && !(target instanceof TypeDescriptor);
		// HINT: nameStrategy can be null

		Map<String, TypeDescriptor> result;
		LocalisedBeanPropertyWrapper wrapper;
		PropertyDescriptor[] descriptors;
		String key;

		wrapper = new LocalisedBeanPropertyWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = new LinkedHashMap<String, TypeDescriptor>();
		descriptors = wrapper.getPropertyDescriptors();
		for (final PropertyDescriptor descriptor : descriptors) {
			String propertyName;
			TypeDescriptor typeDescriptor;

			propertyName = descriptor.getName();
			typeDescriptor = wrapper.getPropertyTypeDescriptor(propertyName);
			if (typeDescriptor != null && //
				!propertyName.equals("class") && !propertyName.equals("transient") && //
				!typeDescriptor.hasAnnotation(java.beans.Transient.class) && //
				!typeDescriptor.hasAnnotation(javax.persistence.Transient.class) && //
				!typeDescriptor.hasAnnotation(org.springframework.data.annotation.Transient.class)) {
				if (kebabNames)
					key = ReflectionHelper.computeKebabName(propertyName);
				else
					key = propertyName;
				result.put(key, typeDescriptor);
			}
		}

		return result;
	}

	public static Class<?> getPropertyClazz(final Object target, final String property) {
		assert target != null;
		assert !StringHelper.isBlank(property);
		assert ReflectionHelper.isPropertyReadable(target, property);

		Class<?> result;
		BeanWrapper wrapper;

		wrapper = new LocalisedBeanPropertyWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.getPropertyType(property);

		return result;
	}

	public static boolean isPropertyReadable(final Object target, final String property) {
		assert target != null;
		assert !StringHelper.isBlank(property);

		boolean result;
		BeanWrapper wrapper;

		wrapper = new LocalisedBeanPropertyWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.isReadableProperty(property);

		return result;
	}

	public static boolean isPropertyWritable(final Object target, final String property) {
		assert target != null;
		assert !StringHelper.isBlank(property);

		boolean result;
		BeanWrapper wrapper;

		wrapper = new LocalisedBeanPropertyWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.isWritableProperty(property);

		return result;
	}

	// Property read-write methods ---------------------------------------------

	public static Object readProperty(final Object target, final String property) {
		assert target != null;
		assert !StringHelper.isBlank(property);
		assert ReflectionHelper.isPropertyReadable(target, property);

		Object result;
		BeanWrapper wrapper;

		wrapper = new LocalisedBeanPropertyWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		result = wrapper.getPropertyValue(property);

		return result;
	}

	public static void writeProperty(final Object target, final String property, final Object object) {
		assert target != null;
		assert !StringHelper.isBlank(property) && ReflectionHelper.isPropertyWritable(target, property);
		// HINT: object can be null

		String realProperty;
		BeanWrapper wrapper;
		ConversionService conversionService;

		if (StringHelper.startsWith(property, "get", true))
			realProperty = property.substring(3);
		else if (StringHelper.startsWith(property, "is", true))
			realProperty = property.substring(2);
		else
			realProperty = property;
		assert !StringHelper.isBlank(realProperty);
		realProperty = StringHelper.smallInitial(realProperty);

		conversionService = SpringHelper.getConversionService();

		wrapper = new LocalisedBeanPropertyWrapper(target);
		wrapper.setAutoGrowNestedPaths(true);
		wrapper.setConversionService(conversionService);
		try {
			wrapper.setPropertyValue(realProperty, object);
		} catch (final NotWritablePropertyException oops) {
			wrapper.setPropertyValue(property, object);
		}
	}

	// Clazz-related methods --------------------------------------------------

	public static List<Class<?>> getAllClazzes(final Object object, final Class<?> rootClazz) {
		assert object != null;
		assert rootClazz != null;

		ArrayList<Class<?>> result;
		Class<?> clazz;

		result = new ArrayList<Class<?>>();
		clazz = object.getClass();
		while (clazz != null && rootClazz.isAssignableFrom(clazz)) {
			result.add(clazz);
			clazz = clazz.getSuperclass();
		}

		return result;
	}

	public static boolean supports(final Object target, final Class<?> clazz) {
		assert target != null;
		assert clazz != null;

		boolean result;

		// TODO: think of something that takes the converters into account.
		result = clazz.isAssignableFrom(target.getClass());

		return result;
	}

	public static boolean isAssignable(final Class<?> targetClazz, final Class<?> sourceClazz) {
		assert sourceClazz != null;
		assert targetClazz != null;

		boolean result;

		// TODO: think of something that takes the converters into account.
		result = targetClazz.isAssignableFrom(sourceClazz);

		return result;
	}

	public static boolean isAssignable(final Class<?> targetClazz, final Object sourceObject) {
		assert targetClazz != null;
		// HINT: sourceObject can be null

		boolean result;

		// TODO: think of something that takes the converters into account.
		result = sourceObject == null || targetClazz.isAssignableFrom(sourceObject.getClass()); // NOSONAR

		return result;
	}

	public static boolean existsClass(final String fullName, final Class<?> base) {
		assert !StringHelper.isBlank(fullName);
		// HINT: base can be null

		boolean result;
		Class<?> clazz;

		try {
			clazz = Class.forName(fullName);
			result = base == null || base.isAssignableFrom(clazz);
		} catch (final ClassNotFoundException e) {
			result = false;
		}

		return result;
	}

	@SuppressWarnings("unchecked")
	public static <T> Class<T> getClass(final String fullName, final Class<T> base) {
		assert !StringHelper.isBlank(fullName);
		// HINT: base can be null
		assert ReflectionHelper.existsClass(fullName, base);

		Class<T> result;

		try {
			result = (Class<T>) Class.forName(fullName);
		} catch (final ClassNotFoundException e) {
			result = null;
		}

		return result;
	}

	// Entity- and datatype-related methods -----------------------------------

	public static List<BeanDefinition> findEntities() {
		List<BeanDefinition> result;
		ClassPathScanningCandidateComponentProvider scanner;
		AnnotationTypeFilter filter;
		Set<BeanDefinition> definitions;

		scanner = new ClassPathScanningCandidateComponentProvider(false);
		filter = new AnnotationTypeFilter(Entity.class);
		scanner.addIncludeFilter(filter);
		definitions = scanner.findCandidateComponents("acme");

		result = new ArrayList<BeanDefinition>();
		result.addAll(definitions);

		return result;
	}

	public static List<BeanDefinition> findSquads() {
		List<BeanDefinition> result;
		ClassPathScanningCandidateComponentProvider scanner;
		AssignableTypeFilter filter;
		Set<BeanDefinition> definitions;

		scanner = new ClassPathScanningCandidateComponentProvider(false);
		filter = new AssignableTypeFilter(AbstractSquad.class);
		scanner.addIncludeFilter(filter);

		definitions = scanner.findCandidateComponents("acme");

		result = new ArrayList<BeanDefinition>();
		result.addAll(definitions);

		return result;
	}

	@SuppressWarnings("unchecked")
	public static Class<AbstractEntity> findEntityClazz(final String simpleName) {
		assert !StringHelper.isBlank(simpleName);

		Class<?> result;

		result = ReflectionHelper.findClazzByAnnotation(simpleName, Entity.class);
		assert result == null || AbstractEntity.class.isAssignableFrom(result) : String.format("Clazz '%s' is not an entity clazz", simpleName);

		return (Class<AbstractEntity>) result;
	}

	@SuppressWarnings("unchecked")
	public static Class<AbstractDatatype> findDatatypeClazz(final String simpleName) {
		assert !StringHelper.isBlank(simpleName);

		Class<?> result;

		result = ReflectionHelper.findClazzByAnnotation(simpleName, Embeddable.class);
		assert result == null || AbstractDatatype.class.isAssignableFrom(result) : String.format("Clazz '%s' is not a datatype clazz", simpleName);

		return (Class<AbstractDatatype>) result;
	}

	// Name-related methods ---------------------------------------------------

	public static String computeJavaName(final String name) {
		assert !StringHelper.isBlank(name);

		String result;

		result = name.replaceAll("\\[([a-zA-Z_$])([a-zA-Z0-9_$-]+)\\]", ".$1$2");

		return result;
	}

	public static String computeCamelName(final String name, final boolean capitaliseFirst) {
		assert !StringHelper.isBlank(name);

		String result;
		String javaName;
		StringBuilder buffer;
		boolean capitalise;

		javaName = ReflectionHelper.computeJavaName(name);
		buffer = new StringBuilder();
		capitalise = capitaliseFirst;
		for (int index = 0; index < javaName.length(); index++) {
			char current;

			current = javaName.charAt(index);
			if (capitalise)
				current = Character.toUpperCase(current);
			if (current != '_' && current != '-')
				buffer.append(current);
			if (current == '.')
				capitalise = capitaliseFirst;
			else
				capitalise = current == '_' || current == '-';
		}
		result = buffer.toString();
		if (StringHelper.isBlank(result))
			result = "_";

		return result;
	}

	public static String computeKebabName(final String name) {
		assert !StringHelper.isBlank(name);

		String result;
		String javaName;
		StringBuilder buffer;

		javaName = ReflectionHelper.computeJavaName(name);
		buffer = new StringBuilder();
		for (int index = 0; index < javaName.length(); index++) {
			char current;

			current = javaName.charAt(index);
			if (index > 0 && Character.isUpperCase(current))
				buffer.append("-");
			current = Character.toLowerCase(current);
			buffer.append(current);
		}
		result = buffer.toString();

		return result;
	}

	// Miscellaneous methods --------------------------------------------------

	public static List<String> findClassPathEntries() {
		List<String> result;
		String[] components;

		result = new ArrayList<String>();
		// HINT: calling EnvironmentHelper::getRequiredProperty is not safe here.  If Spring
		// HINT+ could not load properly, then the environment is not accessible. Using
		// HINT+ System::getProperty will surely work well in every context.
		components = System.getProperty("java.class.path", "null").split(File.pathSeparator);
		Collections.addAll(result, components);

		return result;
	}

	// Ancillary methods ------------------------------------------------------

	private static Class<?> getEffectiveClass(final Object object) {
		Class<?> result;

		if (object == null)
			result = null;
		else if (object instanceof TypeDescriptor)  // NOSONAR
			result = ((TypeDescriptor) object).getObjectType();
		else if (object instanceof Class<?>)
			result = (Class<?>) object;
		else
			result = object.getClass();

		return result;
	}

	private static Class<?> findClazzByAnnotation(final String simpleName, final Class<? extends Annotation> annotation) {
		assert !StringHelper.isBlank(simpleName);
		// HINT: annotation can be null

		Class<?> result;
		Map<String, Class<?>> subcache;

		ReflectionHelper.fillCache(annotation);
		subcache = ReflectionHelper.cache.get(annotation);

		if (subcache.containsKey(simpleName))
			result = subcache.get(simpleName);
		else
			result = null;

		return result;
	}

	private static void fillCache(final Class<? extends Annotation> annotation) {
		// HINT: annotation can be null

		Map<String, Class<?>> subcache;
		ClassPathScanningCandidateComponentProvider scanner;
		Set<BeanDefinition> definitions;
		AnnotationTypeFilter filter;

		if (ReflectionHelper.cache.containsKey(annotation))
			subcache = ReflectionHelper.cache.get(annotation);
		else {
			subcache = new LinkedHashMap<String, Class<?>>();
			ReflectionHelper.cache.put(annotation, subcache);
		}

		if (subcache.isEmpty()) {
			scanner = new ClassPathScanningCandidateComponentProvider(annotation == null);
			if (annotation != null) {
				filter = new AnnotationTypeFilter(annotation);
				scanner.addIncludeFilter(filter);
			}
			definitions = scanner.findCandidateComponents("acme");
			for (final BeanDefinition definition : definitions) {
				String clazzName, simpleName;
				Class<?> clazz;

				clazzName = definition.getBeanClassName();
				clazz = ReflectionHelper.getClass(clazzName, null);
				if (clazz != null) {
					simpleName = clazz.getSimpleName();
					subcache.put(simpleName, clazz);
				}
			}
		}
	}

	public static Type[] findTypeArguments(final Type type) {
		assert type != null && type instanceof Class || type instanceof ParameterizedType;

		Type[] result;
		Type superclass;

		if (type instanceof ParameterizedType)
			result = ((ParameterizedType) type).getActualTypeArguments();
		else {
			superclass = ((Class<?>) type).getGenericSuperclass();
			assert superclass instanceof ParameterizedType;
			result = ((ParameterizedType) superclass).getActualTypeArguments();
		}
		return result;
	}

	public static Class<?> getRawClazz(final Type type) {
		assert type != null && (type instanceof Class || type instanceof ParameterizedType);

		Class<?> result;

		if (type instanceof Class)
			result = (Class<?>) type;
		else
			result = (Class<?>) ((ParameterizedType) type).getRawType();

		return result;
	}

}
