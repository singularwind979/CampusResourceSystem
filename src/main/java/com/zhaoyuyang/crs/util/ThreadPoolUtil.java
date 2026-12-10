package com.zhaoyuyang.crs.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * ThreadPoolUtil provides a global thread pool for running time-consuming
 * background tasks asynchronously, so the console main thread is never blocked.
 */
public final class ThreadPoolUtil {

    private static final int CORE_POOL_SIZE = 2;
    private static final int MAX_POOL_SIZE = CORE_POOL_SIZE * 2;
    private static final long KEEP_ALIVE_SECONDS = 60L;
    private static final int QUEUE_CAPACITY = 256;

    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            KEEP_ALIVE_SECONDS,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<Runnable>(QUEUE_CAPACITY),
            new ThreadPoolExecutor.CallerRunsPolicy());

    /**
     * Private constructor to prevent instantiation.
     */
    private ThreadPoolUtil() {
    }

    /**
     * Submits a task for asynchronous execution. The calling thread returns
     * immediately without waiting for the task to finish.
     *
     * @param task the task to run asynchronously
     */
    public static void execute(Runnable task) {
        EXECUTOR.execute(task);
    }

    /**
     * Submits a value-returning task for asynchronous execution and returns the
     * future result. Use {@link #submitAndGet(Callable)} when the caller wants
     * the result immediately.
     *
     * @param task the task to run asynchronously
     * @param <T>  the result type
     * @return a future representing the pending result
     */
    public static <T> Future<T> submit(Callable<T> task) {
        return EXECUTOR.submit(task);
    }

    /**
     * Submits a task to the thread pool and blocks the calling thread until it
     * completes, returning the result. Any runtime exception thrown inside the
     * task is unwrapped and rethrown, so callers keep the original failure
     * semantics. This is used to offload read-only CPU work (e.g. statistics
     * aggregation) onto pool threads without changing the synchronous contract.
     *
     * @param task the task to run asynchronously
     * @param <T>  the result type
     * @return the task result
     */
    public static <T> T submitAndGet(Callable<T> task) {
        try {
            return EXECUTOR.submit(task).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new RuntimeException(cause);
        }
    }

    /**
     * Shuts down the thread pool gracefully. No new tasks are accepted; already
     * submitted tasks are allowed to finish. If they do not finish within the
     * timeout, remaining tasks are interrupted so the process can exit without
     * losing in-flight work unnecessarily.
     */
    public static void shutdown() {
        EXECUTOR.shutdown();
        try {
            if (!EXECUTOR.awaitTermination(5, TimeUnit.SECONDS)) {
                EXECUTOR.shutdownNow();
            }
        } catch (InterruptedException e) {
            EXECUTOR.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}