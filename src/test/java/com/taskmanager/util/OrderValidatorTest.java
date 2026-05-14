package com.taskmanager.util;

import com.taskmanager.exception.ValidationException;
import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderValidatorTest {

    @Test
    void validate_doesNotThrowForValidOrder() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Valid description");
        assertDoesNotThrow(() -> OrderValidator.validate(order));
    }

    @Test
    void validate_throwsWhenIdIsNull() {
        Order order = new Order(null, OrderPriority.NORMAL, "Valid description");

        ValidationException ex = assertThrows(ValidationException.class,
                () -> OrderValidator.validate(order));

        assertTrue(ex.getMessage().contains("id"));
    }

    @Test
    void validate_throwsWhenDescriptionIsNull() {
        Order order = new Order("id-1", OrderPriority.NORMAL, null);

        assertThrows(ValidationException.class, () -> OrderValidator.validate(order));
    }

    @Test
    void validate_throwsWhenDescriptionTooShort() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "ab"); // minLength is 3

        ValidationException ex = assertThrows(ValidationException.class,
                () -> OrderValidator.validate(order));

        assertTrue(ex.getMessage().contains("description") || ex.getMessage().contains("3"));
    }

    @Test
    void validate_acceptsDescriptionAtMinLength() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "abc"); // exactly 3 chars
        assertDoesNotThrow(() -> OrderValidator.validate(order));
    }

    @Test
    void validate_throwsWhenOrderIsNull() {
        assertThrows(ValidationException.class, () -> OrderValidator.validate(null));
    }

    @Test
    void getOrderPriority_returnsUrgentCorrectly() {
        Order order = new Order("id-1", OrderPriority.URGENT, "Rush order");

        OrderPriority priority = OrderValidator.getOrderPriority(order);

        assertEquals(OrderPriority.URGENT, priority);
    }

    @Test
    void getOrderPriority_returnsNormalCorrectly() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Normal order");

        OrderPriority priority = OrderValidator.getOrderPriority(order);

        assertEquals(OrderPriority.NORMAL, priority);
    }

    @Test
    void getOrderPriority_returnsNormalWhenOrderIsNull() {
        OrderPriority priority = OrderValidator.getOrderPriority(null);
        assertEquals(OrderPriority.NORMAL, priority);
    }
}
