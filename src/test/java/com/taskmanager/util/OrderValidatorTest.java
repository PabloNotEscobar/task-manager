package com.taskmanager.util;

import com.taskmanager.exception.ValidationException;
import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderValidatorTest {

    // ---- validate(): happy path ----

    @Test
    void validate_doesNotThrowForValidOrder() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Valid description");
        assertDoesNotThrow(() -> OrderValidator.validate(order));
    }

    // ---- @NotNull checks ----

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

        ValidationException ex = assertThrows(ValidationException.class,
                () -> OrderValidator.validate(order));

        assertTrue(ex.getMessage().contains("description"));
    }

    @Test
    void validate_throwsWhenOrderIsNull() {
        assertThrows(ValidationException.class, () -> OrderValidator.validate(null));
    }

    // ---- @MinLength checks ----

    @Test
    void validate_throwsWhenDescriptionTooShort() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "ab"); // minLength = 3

        ValidationException ex = assertThrows(ValidationException.class,
                () -> OrderValidator.validate(order));

        assertTrue(ex.getMessage().contains("3"));
    }

    @Test
    void validate_acceptsDescriptionAtExactMinLength() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "abc"); // exactly 3
        assertDoesNotThrow(() -> OrderValidator.validate(order));
    }

    @Test
    void validate_acceptsDescriptionLongerThanMinLength() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "This is a long description");
        assertDoesNotThrow(() -> OrderValidator.validate(order));
    }

    // ---- getOrderPriority() ----

    @Test
    void getOrderPriority_returnsUrgent() {
        Order order = new Order("id-1", OrderPriority.URGENT, "Rush order");
        assertEquals(OrderPriority.URGENT, OrderValidator.getOrderPriority(order));
    }

    @Test
    void getOrderPriority_returnsNormal() {
        Order order = new Order("id-1", OrderPriority.NORMAL, "Normal order");
        assertEquals(OrderPriority.NORMAL, OrderValidator.getOrderPriority(order));
    }

    @Test
    void getOrderPriority_returnsNormalWhenOrderIsNull() {
        assertEquals(OrderPriority.NORMAL, OrderValidator.getOrderPriority(null));
    }
}
