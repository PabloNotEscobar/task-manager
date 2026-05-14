package com.taskmanager.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void constructor_setsAllFieldsCorrectly() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Test description");

        assertEquals("id-1", order.getId());
        assertEquals(OrderPriority.NORMAL, order.getPriority());
        assertEquals("Test description", order.getDescription());
        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void setters_updateFieldsCorrectly() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Old description");

        order.setId("id-2");
        order.setPriority(OrderPriority.URGENT);
        order.setDescription("New description");
        order.setStatus(OrderStatus.PROCESSING);

        assertEquals("id-2", order.getId());
        assertEquals(OrderPriority.URGENT, order.getPriority());
        assertEquals("New description", order.getDescription());
        assertEquals(OrderStatus.PROCESSING, order.getStatus());
    }

    @Test
    void equals_returnsTrueForSameId() {
        Order order1 = new Order("id-1", OrderPriority.NORMAL, "Description A");
        Order order2 = new Order("id-1", OrderPriority.URGENT, "Description B");

        assertEquals(order1, order2);
    }

    @Test
    void equals_returnsFalseForDifferentId() {
        Order order1 = new Order("id-1", OrderPriority.NORMAL, "Description");
        Order order2 = new Order("id-2", OrderPriority.NORMAL, "Description");

        assertNotEquals(order1, order2);
    }

    @Test
    void equals_returnsFalseForNull() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Description");
        assertNotEquals(null, order);
    }

    @Test
    void equals_returnsTrueForSameReference() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Description");
        assertEquals(order, order);
    }

    @Test
    void hashCode_equalForSameId() {
        Order order1 = new Order("id-1", OrderPriority.NORMAL, "Description A");
        Order order2 = new Order("id-1", OrderPriority.URGENT, "Description B");

        assertEquals(order1.hashCode(), order2.hashCode());
    }

    @Test
    void toString_containsAllRelevantFields() {
        Order order = new Order("id-42", OrderPriority.URGENT, "Rush delivery");
        String result = order.toString();

        assertTrue(result.contains("id-42"));
        assertTrue(result.contains("URGENT"));
        assertTrue(result.contains("Rush delivery"));
        assertTrue(result.contains("NEW"));
    }

    @Test
    void statusTransition_fromNewToProcessingToDone() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Some order");
        assertEquals(OrderStatus.NEW, order.getStatus());

        order.setStatus(OrderStatus.PROCESSING);
        assertEquals(OrderStatus.PROCESSING, order.getStatus());

        order.setStatus(OrderStatus.DONE);
        assertEquals(OrderStatus.DONE, order.getStatus());
    }
}
