package com.zhaoyuyang.crs.util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/**
 * Generic reflection utilities for inspecting and copying plain Java objects.
 * Operates only on conventional private fields with standard {@code get}/{@code is}
 * getters and {@code set} setters; static members are ignored. Built on pure JDK
 * reflection so it works with any entity or DTO without per-class code.
 * <p>
 * Every public method degrades safely on reflection failure: it never propagates
 * reflection exceptions to the caller, so business flow is never disrupted.
 */
public final class ObjectReflectUtil {

    private ObjectReflectUtil() {
    }

    /**
     * Builds a readable string for an object by reflectively reading its getters.
     * JDK value types (String, numbers, enums, dates, collections, ...) keep their
     * own {@code toString()}; project types are serialized as
     * {@code ClassName{field=value, ...}}, with {@code null} fields shown literally.
     *
     * @param obj the object to describe, may be {@code null}
     * @return the readable string, or {@code ""} when {@code obj} is {@code null}
     */
    public static String objectToString(Object obj) {
        if (obj == null) {
            return "";
        }
        if (isNativeType(obj.getClass())) {
            return obj.toString();
        }
        try {
            return buildString(obj);
        } catch (IllegalAccessException | InvocationTargetException e) {
            return obj.toString();
        }
    }

    /**
     * Copies same-named, type-compatible properties from {@code source} into a fresh
     * instance of {@code targetCls}. Properties missing on the target or with
     * incompatible types are silently skipped; no exception is thrown.
     *
     * @param source    the object to read properties from, may be {@code null}
     * @param targetCls the target type, which must expose a no-arg constructor
     * @param <T>       the target type
     * @return a populated target instance, or {@code null} when {@code source} is
     *         {@code null} or the target cannot be instantiated
     */
    public static <T> T copyProperties(Object source, Class<T> targetCls) {
        if (source == null) {
            return null;
        }
        T target;
        try {
            target = targetCls.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            return null;
        }
        for (Method getter : findGetters(source.getClass())) {
            copyProperty(source, target, getter);
        }
        return target;
    }

    /**
     * Reports whether every instance field of {@code obj} is {@code null}.
     * Primitive fields hold their default value (never {@code null}), so any object
     * with a primitive field returns {@code false}.
     *
     * @param obj the object to inspect, may be {@code null}
     * @return {@code true} if {@code obj} is {@code null} or all its fields are
     *         {@code null}; {@code false} if any field is non-null or a field
     *         cannot be read
     */
    public static boolean isAllFieldNull(Object obj) {
        if (obj == null) {
            return true;
        }
        try {
            for (Class<?> type = obj.getClass(); type != null && type != Object.class;
                 type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())) {
                        continue;
                    }
                    field.setAccessible(true);
                    if (field.get(obj) != null) {
                        return false;
                    }
                }
            }
            return true;
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    /**
     * Builds the {@code ClassName{field=value, ...}} representation of a project
     * type by reading each getter.
     *
     * @param obj the object to serialize
     * @return the field-by-field string representation
     */
    private static String buildString(Object obj)
            throws IllegalAccessException, InvocationTargetException {
        StringBuilder sb = new StringBuilder();
        sb.append(obj.getClass().getSimpleName()).append('{');
        boolean first = true;
        for (Method getter : findGetters(obj.getClass())) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append(propertyName(getter)).append('=');
            Object value = getter.invoke(obj);
            sb.append(value == null ? "null" : String.valueOf(value));
        }
        sb.append('}');
        return sb.toString();
    }

    /**
     * Copies a single property from {@code source} to {@code target} when a
     * compatible setter exists; any reflection failure skips the property.
     *
     * @param source the object to read from
     * @param target the object to write to
     * @param getter the source accessor for the property
     */
    private static void copyProperty(Object source, Object target, Method getter) {
        try {
            Object value = getter.invoke(source);
            Method setter = findSetter(target.getClass(), propertyName(getter),
                    getter.getReturnType());
            if (setter != null) {
                setter.invoke(target, value);
            }
        } catch (ReflectiveOperationException ignored) {
            // skip incompatible or inaccessible property
        }
    }

    /**
     * Finds the setter on {@code type} for {@code property} whose parameter type can
     * accept values of {@code sourceType}.
     *
     * @param type       the target type to inspect
     * @param property   the property name to look up
     * @param sourceType the type of the value being assigned
     * @return the matching setter, or {@code null} if none exists
     */
    private static Method findSetter(Class<?> type, String property, Class<?> sourceType) {
        return Arrays.stream(type.getMethods())
                .filter(method -> isSetter(method)
                        && propertyName(method).equals(property)
                        && typeMatches(method.getParameterTypes()[0], sourceType))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns every standard getter declared on {@code type} (and its supertypes),
     * in the order {@link Class#getMethods()} returns them.
     *
     * @param type the type to inspect
     * @return the getter methods
     */
    private static Method[] findGetters(Class<?> type) {
        return Arrays.stream(type.getMethods())
                .filter(ObjectReflectUtil::isGetter)
                .toArray(Method[]::new);
    }

    /**
     * Whether a method is a standard getter: non-static, no arguments, non-void
     * return, named {@code getXxx} or {@code isXxx}. {@code getClass} is excluded.
     *
     * @param method the method to inspect
     * @return {@code true} if the method is a getter
     */
    private static boolean isGetter(Method method) {
        if (Modifier.isStatic(method.getModifiers())
                || method.getParameterCount() != 0
                || method.getReturnType() == void.class
                || method.getName().equals("getClass")) {
            return false;
        }
        String name = method.getName();
        return (name.startsWith("get") && name.length() > 3)
                || (name.startsWith("is") && name.length() > 2);
    }

    /**
     * Whether a method is a standard setter: non-static, exactly one argument, void
     * return, named {@code setXxx}.
     *
     * @param method the method to inspect
     * @return {@code true} if the method is a setter
     */
    private static boolean isSetter(Method method) {
        if (Modifier.isStatic(method.getModifiers())
                || method.getParameterCount() != 1
                || method.getReturnType() != void.class) {
            return false;
        }
        String name = method.getName();
        return name.startsWith("set") && name.length() > 3;
    }

    /**
     * Derives the property name from an accessor: {@code getName} -> {@code name},
     * {@code isEnabled} -> {@code enabled}, {@code setName} -> {@code name}.
     *
     * @param accessor a getter or setter method
     * @return the property name with a lowercase first character
     */
    private static String propertyName(Method accessor) {
        String name = accessor.getName();
        String raw = (name.startsWith("get") || name.startsWith("set"))
                ? name.substring(3)
                : name.substring(2);
        return Character.toLowerCase(raw.charAt(0)) + raw.substring(1);
    }

    /**
     * Whether a {@code sourceType} value can be assigned to a {@code targetType}
     * parameter, including primitive/boxing equivalence.
     *
     * @param targetType the declared parameter type
     * @param sourceType the actual value type
     * @return {@code true} if the value can be assigned to the parameter
     */
    private static boolean typeMatches(Class<?> targetType, Class<?> sourceType) {
        return targetType.isAssignableFrom(sourceType)
                || wrapperMatches(targetType, sourceType)
                || wrapperMatches(sourceType, targetType);
    }

    /**
     * Whether an actual class is the boxed wrapper of a declared primitive.
     *
     * @param primitive the declared primitive type
     * @param actual    the actual value's class
     * @return {@code true} if {@code actual} is the wrapper of {@code primitive}
     */
    private static boolean wrapperMatches(Class<?> primitive, Class<?> actual) {
        return primitive == int.class     && actual == Integer.class
            || primitive == long.class    && actual == Long.class
            || primitive == boolean.class && actual == Boolean.class
            || primitive == double.class  && actual == Double.class
            || primitive == float.class   && actual == Float.class
            || primitive == char.class    && actual == Character.class
            || primitive == byte.class    && actual == Byte.class
            || primitive == short.class   && actual == Short.class;
    }

    /**
     * Whether a type already provides a sensible {@code toString()}; only plain
     * project beans are reflected field-by-field.
     *
     * @param type the type to inspect
     * @return {@code true} if the type is a JDK type or an enum
     */
    private static boolean isNativeType(Class<?> type) {
        return type.isEnum() || type.getName().startsWith("java.");
    }
}