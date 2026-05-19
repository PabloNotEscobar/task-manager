package com.taskmanager.service;

import com.taskmanager.exception.ValidationException;
import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;
import com.taskmanager.util.OrderValidator;

import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Producer thread: generates orders and places them into the shared queue.
 * Every third order is marked URGENT to demonstrate priority handling.
 */
public class OrderProducer implements Runnable {

    private final BlockingQueue<Order> orderQueue;
    private final int totalOrders;
    private final AtomicBoolean producerFinished;

    public OrderProducer(BlockingQueue<Order> orderQueue, int totalOrders, AtomicBoolean producerFinished) {
        this.orderQueue = orderQueue;
        this.totalOrders = totalOrders;
        this.producerFinished = producerFinished;
    }

    @Override
    public void run() {
        for (int i = 1; i <= totalOrders; i++) {
            OrderPriority priority = (i % 3 == 0) ? OrderPriority.URGENT : OrderPriority.NORMAL;
            Order order = new Order(UUID.randomUUID().toString(), priority, "Order description #" + i);

            try {
                OrderValidator.validate(order);
                orderQueue.put(order);
                System.out.println("[Producer] Created " + order);
                Thread.sleep(100);
            } catch (ValidationException e) {
                System.err.println("[Producer] Skipping invalid order: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[Producer] Interrupted, stopping.");
                break;
            }
        }

        producerFinished.set(true);
        System.out.println("[Producer] Finished. Total orders queued: " + orderQueue.size() + " remaining.");
    }
}
