package com.zhaoyuyang.crs.util;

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
     * Shuts down the thread pool. No new tasks are accepted; already submitted
     * tasks are allowed to finish.
     */
    public static void shutdown() {
        EXECUTOR.shutdown();
    }
}