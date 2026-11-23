package com.zhaoyuyang.crs.common;

/**
 * Generic result wrapper for business operation outcomes.
 * Unified return type: status flag, data, and message.
 *
 * @param <T> the type of data carried on success
 */
public class Result<T> {

    private final boolean status;
    private final T data;
    private final String message;

    private Result(boolean status, T data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    /**
     * Creates a successful result with data.
     *
     * @param <T>  the data type
     * @param data the returned data
     * @return a success result carrying the data
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(true, data, "Operation successful");
    }

    /**
     * Creates a successful result with a custom message and no data.
     *
     * @param <T>     the data type
     * @param message the success message
     * @return a success result with no data
     */
    public static <T> Result<T> success(String message) {
        return new Result<>(true, null, message);
    }

    /**
     * Creates a successful result with both a custom message and data.
     *
     * @param <T>     the data type
     * @param message the success message
     * @param data    the returned data
     * @return a success result carrying the data and message
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(true, data, message);
    }

    /**
     * Creates a failed result with an error message.
     *
     * @param <T>     the data type
     * @param message the failure message
     * @return a fail result with no data
     */
    public static <T> Result<T> fail(String message) {
        return new Result<>(false, null, message);
    }

    /**
     * Returns whether the operation succeeded.
     *
     * @return {@code true} if the operation succeeded
     */
    public boolean isSuccess() {
        return status;
    }

    /**
     * Returns whether the operation failed.
     *
     * @return {@code true} if the operation failed
     */
    public boolean isFail() {
        return !status;
    }

    /**
     * Returns the data carried by this result. May be {@code null}.
     *
     * @return the wrapped data
     */
    public T getData() {
        return data;
    }

    /**
     * Returns the human-readable result message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns a string representation of this result.
     *
     * @return a string with status, data, and message fields
     */
    @Override
    public String toString() {
        return "Result{" +
                "status=" + status +
                ", data=" + data +
                ", message='" + message + '\'' +
                '}';
    }
}