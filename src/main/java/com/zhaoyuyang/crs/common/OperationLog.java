package com.zhaoyuyang.crs.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a business method for automatic operation-log recording.
 * Methods carrying this annotation are intercepted by {@link LogAspect},
 * which captures the operator, input parameters, return value and any
 * exception, then persists an {@code OperationLogRecord}.
 * Read-only or non-audited methods should omit this annotation.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {

    /**
     * Returns the human-readable description of the operation.
     *
     * @return the operation description
     */
    String value();
}