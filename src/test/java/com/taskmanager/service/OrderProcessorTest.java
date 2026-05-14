package com.taskmanager.service;

import com.taskmanager.model.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderProcessorTest {

    @Test
    void startAndAwaitCompletion_processesAllOrders() throws InterruptedException {
        OrderProcessor processor = new OrderProcessor();
        processor.start();
        processor.awaitCompletion();

        assertEquals(10, processor.getProcessedOrders().size());
    }

    @Test
    void getOrderQueue_isEmptyAfterCompletion() throws InterruptedException {
        OrderProcessor processor = new OrderProcessor();
        processor.start();
        processor.awaitCompletion();

        assertTrue(processor.getOrderQueue().isEmpty());
    }

    @Test
    void getProcessedOrders_allOrdersHaveDoneStatus() throws InterruptedException {
        OrderProcessor processor = new OrderProcessor();
        processor.start();
        processor.awaitCompletion();

        for (Order order : processor.getProcessedOrders().values()) {
            assertEquals(
                    com.taskmanager.model.OrderStatus.DONE,
                    order.getStatus(),
                    "Order " + order.getId() + " should have DONE status"
            );
        }
    }

    @Test
    void getProducerFinished_isTrueAfterCompletion() throws InterruptedException {
        OrderProcessor processor = new OrderProcessor();
        processor.start();
        processor.awaitCompletion();

        assertTrue(processor.getProducerFinished().get());
    }
}
