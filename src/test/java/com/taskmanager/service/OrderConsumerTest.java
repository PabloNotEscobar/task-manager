package com.taskmanager.service;

import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;
import com.taskmanager.model.OrderStatus;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class OrderConsumerTest {

    @Test
    void run_processesAllOrdersFromQueue() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        ConcurrentHashMap<String, Order> processedOrders = new ConcurrentHashMap<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        queue.add(new Order("id-1", OrderPriority.NORMAL, "Order one"));
        queue.add(new Order("id-2", OrderPriority.URGENT, "Order two"));
        producerFinished.set(true);

        OrderConsumer consumer = new OrderConsumer(queue, processedOrders, producerFinished, "Consumer-1");
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(5000);

        assertEquals(2, processedOrders.size());
        assertTrue(processedOrders.containsKey("id-1"));
        assertTrue(processedOrders.containsKey("id-2"));
    }

    @Test
    void run_setsOrderStatusToDone() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        ConcurrentHashMap<String, Order> processedOrders = new ConcurrentHashMap<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        Order order = new Order("id-1", OrderPriority.NORMAL, "Some order");
        queue.add(order);
        producerFinished.set(true);

        OrderConsumer consumer = new OrderConsumer(queue, processedOrders, producerFinished, "Consumer-1");
        Thread thread = new Thread(consumer);
        thread.start();
        thread.join(3000);

        assertEquals(OrderStatus.DONE, processedOrders.get("id-1").getStatus());
    }

    @Test
    void processOrder_normalOrder_setsStatusToDone() {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        ConcurrentHashMap<String, Order> processedOrders = new ConcurrentHashMap<>();
        AtomicBoolean producerFinished = new AtomicBoolean(true);

        OrderConsumer consumer = new OrderConsumer(queue, processedOrders, producerFinished, "Consumer-Test");
        Order order = new Order("id-1", OrderPriority.NORMAL, "Normal order");

        consumer.processOrder(order);

        assertEquals(OrderStatus.DONE, order.getStatus());
        assertTrue(processedOrders.containsKey("id-1"));
    }

    @Test
    void processOrder_urgentOrder_setsStatusToDone() {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        ConcurrentHashMap<String, Order> processedOrders = new ConcurrentHashMap<>();
        AtomicBoolean producerFinished = new AtomicBoolean(true);

        OrderConsumer consumer = new OrderConsumer(queue, processedOrders, producerFinished, "Consumer-Test");
        Order order = new Order("id-2", OrderPriority.URGENT, "Urgent order");

        consumer.processOrder(order);

        assertEquals(OrderStatus.DONE, order.getStatus());
        assertTrue(processedOrders.containsKey("id-2"));
    }

    @Test
    void run_stopsGracefullyOnInterrupt() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        ConcurrentHashMap<String, Order> processedOrders = new ConcurrentHashMap<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        OrderConsumer consumer = new OrderConsumer(queue, processedOrders, producerFinished, "Consumer-1");
        Thread thread = new Thread(consumer);
        thread.start();

        Thread.sleep(100);
        thread.interrupt();
        thread.join(2000);

        assertFalse(thread.isAlive());
    }

    @Test
    void getName_returnsCorrectName() {
        OrderConsumer consumer = new OrderConsumer(
                new LinkedBlockingQueue<>(),
                new ConcurrentHashMap<>(),
                new AtomicBoolean(false),
                "Consumer-42"
        );

        assertEquals("Consumer-42", consumer.getName());
    }
}
