package com.taskmanager.service;

import com.taskmanager.model.Order;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Orchestrates the order processing pipeline.
 * Starts one Producer and two Consumer threads via an ExecutorService.
 */
public class OrderProcessor {

    private static final int CONSUMER_COUNT   = 2;
    private static final int TOTAL_ORDERS     = 10;
    private static final int SHUTDOWN_TIMEOUT = 30;

    private final BlockingQueue<Order> orderQueue;
    private final ConcurrentHashMap<String, Order> processedOrders;
    private final AtomicBoolean producerFinished;
    private ExecutorService executorService;

    public OrderProcessor() {
        this.orderQueue       = new LinkedBlockingQueue<>();
        this.processedOrders  = new ConcurrentHashMap<>();
        this.producerFinished = new AtomicBoolean(false);
    }

    /**
     * Submits the producer and consumers to the thread pool and starts processing.
     */
    public void start() {
        executorService = Executors.newFixedThreadPool(CONSUMER_COUNT + 1);

        executorService.submit(new OrderProducer(orderQueue, TOTAL_ORDERS, producerFinished));

        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            executorService.submit(
                    new OrderConsumer(orderQueue, processedOrders, producerFinished, "Consumer-" + i)
            );
        }

        executorService.shutdown();
    }

    /**
     * Waits for all threads to finish and prints a summary.
     *
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    public void awaitCompletion() throws InterruptedException {
        if (executorService != null) {
            boolean finished = executorService.awaitTermination(SHUTDOWN_TIMEOUT, TimeUnit.SECONDS);
            if (!finished) {
                System.err.println("Timeout: not all tasks completed within " + SHUTDOWN_TIMEOUT + "s");
                executorService.shutdownNow();
            }
        }
        System.out.println("\n=== Processing complete ===");
        System.out.println("Total processed orders: " + processedOrders.size());
    }

    public ConcurrentHashMap<String, Order> getProcessedOrders() {
        return processedOrders;
    }

    public BlockingQueue<Order> getOrderQueue() {
        return orderQueue;
    }

    public AtomicBoolean getProducerFinished() {
        return producerFinished;
    }
}
