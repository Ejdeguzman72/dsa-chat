
package com.dsa.chat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class ExecutorServiceConfig {

    @Bean(name = "chatExecutor", destroyMethod = "shutdown")
    public ExecutorService chatExecutor() {

        int corePoolSize = 4;
        int maximumPoolSize = 8;
        long keepAliveTime = 60;
        int queueCapacity = 100;

        BlockingQueue<Runnable> workQueue =
                new ArrayBlockingQueue<>(queueCapacity);

        AtomicInteger threadCounter = new AtomicInteger(1);

        ThreadFactory threadFactory = task -> {
            Thread thread = new Thread(task);

            thread.setName(
                    "dsa-chat-worker-" + threadCounter.getAndIncrement()
            );

            thread.setDaemon(false);

            return thread;
        };

        RejectedExecutionHandler rejectionHandler =
                new ThreadPoolExecutor.AbortPolicy();

        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                corePoolSize,
                maximumPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                workQueue,
                threadFactory,
                rejectionHandler
        );

        executor.allowCoreThreadTimeOut(false);

        executor.prestartAllCoreThreads();

        return executor;
    }
}
