package com.taskmanager.service;

import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;
import com.taskmanager.model.OrderStatus;
import com.taskmanager.util.OrderValidator;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Consumer thread: polls the shared queue and processes each order.
 * URGENT orders are processed faster than NORMAL ones.
 */
public class OrderConsumer implements Runnable {

    private static final int URGENT_DELAY_MS  = 150;
    private static final int NORMAL_DELAY_MS  = 300;
    private static final int POLL_TIMEOUT_MS  = 200;

    private final BlockingQueue<Order> orderQueue;
    private final ConcurrentHashMap<String, Order> processedOrders;
    private final AtomicBoolean producerFinished;
    private final String name;

    public OrderConsumer(BlockingQueue<Order> orderQueue,
                         ConcurrentHashMap<String, Order> processedOrders,
                         AtomicBoolean producerFinished,
                         String name) {
        this.orderQueue = orderQueue;
        this.processedOrders = processedOrders;
        this.producerFinished = producerFinished;
        this.name = name;
    }

    @Override
    public void run() {
        while (!producerFinished.get() || !orderQueue.isEmpty()) {
            try {
                Order order = orderQueue.poll(POLL_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                if (order != null) {
                    processOrder(order);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[" + name + "] Interrupted, stopping.");
                break;
            }
        }
        System.out.println("[" + name + "] Finished processing.");
    }

    void processOrder(Order order) {
        order.setStatus(OrderStatus.PROCESSING);
        System.out.println("[" + name + "] Processing " + order);

        OrderPriority priority = OrderValidator.getOrderPriority(order);
        int delay = (priority == OrderPriority.URGENT) ? URGENT_DELAY_MS : NORMAL_DELAY_MS;

        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        order.setStatus(OrderStatus.DONE);
        processedOrders.put(order.getId(), order);
        System.out.println("[" + name + "] Done " + order);
    }

    public String getName() {
        return name;
    }
}
