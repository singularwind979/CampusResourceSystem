package com.zhaoyuyang.crs.common;

import com.zhaoyuyang.crs.dao.DaoFactory;
import com.zhaoyuyang.crs.dao.OperationLogDao;
import com.zhaoyuyang.crs.entity.OperationLogRecord;
import com.zhaoyuyang.crs.util.ObjectReflectUtil;
import com.zhaoyuyang.crs.util.ThreadPoolUtil;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Lightweight aspect that records operation logs for {@link OperationLog}-annotated methods.
 * Uses pure JDK reflection: the caller routes an invocation through {@link #invoke},
 * the aspect resolves the target method, executes it, and persists an
 * {@link OperationLogRecord} for both success and failure when the method is annotated.
 * Logging failures never interrupt the business flow, and the original result or
 * exception is returned to the caller unchanged.
 */
public final class LogAspect {

    private static final OperationLogDao logDao = DaoFactory.getOperationLogDao();

    private LogAspect() {
    }

    /**
     * Routes a business method invocation through the logging aspect.
     * If the resolved method carries no {@link OperationLog} annotation, it is
     * executed directly without recording any log. The original return value is
     * returned as-is; any exception thrown by the target method is rethrown
     * unchanged after the log is persisted.
     *
     * @param target     the target object owning the method
     * @param methodName the name of the method to invoke
     * @param operator   the username of the current operator, may be {@code null}
     * @param args       the arguments to pass to the method
     * @return the value returned by the target method, or {@code null} for void methods
     */
    public static Object invoke(Object target, String methodName, String operator, Object... args) {
        Method method = findMethod(target.getClass(), methodName, args);
        Outcome outcome = execute(method, target, args);
        if (isLogged(method)) {
            recordLog(target, method, operator, args, outcome);
        }
            return outcome.complete();
    }

    /**
     * Finds the declared method on the given type by name and a compatible signature.
     *
     * @param type       the target type to inspect
     * @param methodName the method name to look up
     * @param args       the caller-provided arguments
     * @return the matching method
     * @throws IllegalStateException if no method matches
     */
    private static Method findMethod(Class<?> type, String methodName, Object[] args) {
        return Arrays.stream(type.getDeclaredMethods())
                .filter(method -> nameMatches(method, methodName))
                .filter(method -> argsMatch(method, args))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No matching method " + methodName + " with " + args.length
                                + " argument(s) on " + type.getName()));
    }

    /**
     * Checks whether a method's name equals the given name.
     *
     * @param method the method to inspect
     * @param name   the name to match against
     * @return {@code true} if the method's name equals {@code name}
     */
    private static boolean nameMatches(Method method, String name) {
        return method.getName().equals(name);
    }

    /**
     * Checks whether a method's parameter count and types are compatible with the
     * given arguments. Argument order is enforced by comparing each position
     * independently, and primitive parameters accept their boxed wrapper type.
     *
     * @param method the method to inspect
     * @param args   the caller-provided arguments
     * @return {@code true} if the arguments can be passed to the method
     */
    private static boolean argsMatch(Method method, Object[] args) {
        Class<?>[] paramTypes = method.getParameterTypes();
        if (paramTypes.length != args.length) {
            return false;
        }
        for (int i = 0; i < args.length; i++) {
            if (!typeMatches(paramTypes[i], args[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks whether an argument value can be passed to a declared parameter.
     * A {@code null} argument is compatible with any non-primitive parameter;
     * primitive and non-primitive parameters are then compared separately, with
     * primitive parameters accepting their boxed wrapper type.
     *
     * @param declared the declared parameter type
     * @param arg      the argument value, may be {@code null}
     * @return {@code true} if the argument can be passed to the parameter
     */
    private static boolean typeMatches(Class<?> declared, Object arg) {
        if (arg == null) {
            return !declared.isPrimitive();
        }
        return declared.isPrimitive()
                ? wrapperMatches(declared, arg.getClass())
                : declared.isAssignableFrom(arg.getClass());
    }

    /**
     * Checks whether an actual class is the boxed wrapper of a declared primitive.
     *
     * @param primitive the declared primitive parameter type
     * @param actual    the actual argument's class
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
     * Invokes the target method and captures its outcome: either the returned value
     * or the thrown exception. Reflection wraps business exceptions in
     * {@link InvocationTargetException}, so the original cause is unwrapped here.
     *
     * @param method the method to invoke
     * @param target the target object to invoke on
     * @param args   the arguments to pass
     * @return the captured {@link Outcome}
     */
    private static Outcome execute(Method method, Object target, Object[] args) {
        try {
            return Outcome.success(method.invoke(target, args));
        } catch (InvocationTargetException e) {
            return Outcome.failure(unwrap(e));
        } catch (IllegalAccessException e) {
            return Outcome.failure(new RuntimeException(e));
        }
    }

    /**
     * Extracts the original business exception wrapped by an
     * {@link InvocationTargetException}; falls back to the wrapper itself when no
     * cause is present. Business exceptions in this project are all
     * {@link RuntimeException}s; an unexpected checked cause is wrapped defensively.
     *
     * @param e the reflection wrapper exception
     * @return the unwrapped cause as a runtime exception, or the wrapper itself
     */
    private static RuntimeException unwrap(InvocationTargetException e) {
        Throwable cause = e.getCause();
        Throwable actual = cause != null ? cause : e;
        return actual instanceof RuntimeException
                ? (RuntimeException) actual
                : new RuntimeException(actual);
    }

    /**
     * Checks whether a method is annotated with {@link OperationLog}.
     *
     * @param method the method to inspect
     * @return {@code true} if the method carries the annotation
     */
    private static boolean isLogged(Method method) {
        return method.isAnnotationPresent(OperationLog.class);
    }

    /**
     * Builds an {@link OperationLogRecord} for the invocation and persists it via the
     * DAO. Any failure during persistence is swallowed so that logging never disrupts
     * the business flow.
     *
     * @param target   the target object the method was invoked on
     * @param method   the invoked method
     * @param operator the operator username
     * @param args     the invocation arguments
     * @param outcome  the captured execution outcome
     */
    private static void recordLog(Object target, Method method, String operator,
                                  Object[] args, Outcome outcome) {
        try {
            OperationLogRecord record = buildRecord(target, method, operator, args, outcome);
            ThreadPoolUtil.execute(() -> logDao.append(record));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Assembles an {@link OperationLogRecord} from the invocation context and outcome.
     *
     * @param target   the target object the method was invoked on
     * @param method   the invoked method
     * @param operator the operator username
     * @param args     the invocation arguments
     * @param outcome  the captured execution outcome
     * @return the populated record
     */
    private static OperationLogRecord buildRecord(Object target, Method method, String operator,
                                                  Object[] args, Outcome outcome) {
        OperationLogRecord record = new OperationLogRecord();
        record.setUsername(operator == null ? "anonymous" : operator);
        record.setOperateTime(LocalDateTime.now());
        record.setMethodFullName(target.getClass().getSimpleName() + "." + method.getName());
        record.setOperationDesc(method.getAnnotation(OperationLog.class).value());
        record.setParams(serializeArgs(args));
        record.setResultInfo(outcome.isSuccess()
                ? (method.getReturnType() == void.class
                        ? "void"
                        : (outcome.value == null
                                ? "null"
                                : ObjectReflectUtil.objectToString(outcome.value)))
                : "");
        record.setExceptionMsg(outcome.isFailure()
                ? (outcome.thrown.getMessage() != null
                        ? outcome.thrown.getMessage()
                        : outcome.thrown.getClass().getName())
                : "");
        return record;
    }

    /**
     * Serializes invocation arguments into a {@code [a, b, c]} string. Each element
     * is reflected via {@link ObjectReflectUtil}; {@code null} elements are shown
     * literally so the log keeps the same shape as {@code Arrays.toString}.
     *
     * @param args the invocation arguments
     * @return the bracketed, comma-separated argument description
     */
    private static String serializeArgs(Object[] args) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(args[i] == null ? "null" : ObjectReflectUtil.objectToString(args[i]));
        }
        return sb.append("]").toString();
    }

    /**
     * Immutable snapshot of a method execution: either a returned value or a thrown
     * exception. Human-readable descriptions are derived on demand from this raw state
     * rather than stored alongside it.
     */
    private static final class Outcome {
        private final Object value;
        private final RuntimeException thrown;

        private Outcome(Object value, RuntimeException thrown) {
            this.value = value;
            this.thrown = thrown;
        }

        private static Outcome success(Object value) {
            return new Outcome(value, null);
        }

        private static Outcome failure(RuntimeException thrown) {
            return new Outcome(null, thrown);
        }

        /**
         * @return {@code true} if the method returned normally without throwing
         */
        private boolean isSuccess() {
            return thrown == null;
        }

        /**
         * @return {@code true} if the method threw an exception
         */
        private boolean isFailure() {
            return thrown != null;
        }

        /**
         * Completes this execution: returns the captured value on success, or
         * rethrows the captured exception unchanged so the original exception
         * type reaches the caller.
         *
         * @return the method's return value, or never returns on failure
         */
        private Object complete() {
            if (thrown != null) {
                throw thrown;
            }
            return value;
        }
    }
}