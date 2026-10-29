package com.zhaoyuyang.crs.entity;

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

    /** Successful operation with data. */
    public static <T> Result<T> success(T data) {
        return new Result<>(true, data, "Operation successful");
    }

    /** Successful operation with a custom message and no data. */
    public static <T> Result<T> success(String message) {
        return new Result<>(true, null, message);
    }

    /** Successful operation with a custom message and data. */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(true, data, message);
    }

    /** Failed operation with an error message. */
    public static <T> Result<T> fail(String message) {
        return new Result<>(false, null, message);
    }

    public boolean isSuccess() {
        return status;
    }

    public boolean isFail() {
        return !status;
    }

    public T getData() {
        return data;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "Result{" +
                "status=" + status +
                ", data=" + data +
                ", message='" + message + '\'' +
                '}';
    }
}