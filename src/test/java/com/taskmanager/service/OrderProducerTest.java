package com.taskmanager.service;

import com.taskmanager.model.Order;
import org.junit.jupiter.api.Test;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class OrderProducerTest {

    @Test
    void run_addsExpectedNumberOfOrdersToQueue() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        OrderProducer producer = new OrderProducer(queue, 5, producerFinished);

        Thread thread = new Thread(producer);
        thread.start();
        thread.join(5000);

        assertEquals(5, queue.size());
        assertTrue(producerFinished.get());
    }

    @Test
    void run_setsProducerFinishedToTrue() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        OrderProducer producer = new OrderProducer(queue, 2, producerFinished);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join(3000);

        assertTrue(producerFinished.get());
    }

    @Test
    void run_producesZeroOrdersWhenTotalIsZero() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        OrderProducer producer = new OrderProducer(queue, 0, producerFinished);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join(1000);

        assertTrue(queue.isEmpty());
        assertTrue(producerFinished.get());
    }

    @Test
    void run_orderIdsAreUnique() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>();
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        OrderProducer producer = new OrderProducer(queue, 5, producerFinished);
        Thread thread = new Thread(producer);
        thread.start();
        thread.join(5000);

        long uniqueIds = queue.stream().map(Order::getId).distinct().count();
        assertEquals(5, uniqueIds);
    }

    @Test
    void run_stopsGracefullyOnInterrupt() throws InterruptedException {
        LinkedBlockingQueue<Order> queue = new LinkedBlockingQueue<>(1);
        AtomicBoolean producerFinished = new AtomicBoolean(false);

        OrderProducer producer = new OrderProducer(queue, 100, producerFinished);
        Thread thread = new Thread(producer);
        thread.start();

        Thread.sleep(300);
        thread.interrupt();
        thread.join(2000);

        assertFalse(thread.isAlive());
    }
}
