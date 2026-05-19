package com.taskmanager.util;

import com.taskmanager.annotation.MinLength;
import com.taskmanager.annotation.NotNull;
import com.taskmanager.annotation.OrderType;
import com.taskmanager.exception.ValidationException;
import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;

import java.lang.reflect.Field;

/**
 * Validates Order objects using reflection and custom annotations.
 * Each annotation is handled by its own dedicated method (SRP).
 */
public class OrderValidator {

    private OrderValidator() {
        // utility class
    }

    /**
     * Validates all annotated fields in the given order.
     * Checks {@link NotNull} first, then {@link MinLength}.
     *
     * @param order the order to validate
     * @throws ValidationException if any field fails validation
     */
    public static void validate(Order order) {
        if (order == null) {
            throw new ValidationException("Order cannot be null");
        }

        for (Field field : order.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object value = readField(field, order);

            checkNotNull(field, value);
            checkMinLength(field, value);
        }
    }

    /**
     * Uses reflection to find the field marked with {@link OrderType}
     * and returns its value as an {@link OrderPriority}.
     *
     * @param order the order to inspect
     * @return the priority of the order, or NORMAL if the field is not found
     */
    public static OrderPriority getOrderPriority(Order order) {
        if (order == null) {
            return OrderPriority.NORMAL;
        }

        for (Field field : order.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(OrderType.class)) {
                continue;
            }
            field.setAccessible(true);
            Object value = readField(field, order);
            if (value instanceof OrderPriority priority) {
                return priority;
            }
        }

        return OrderPriority.NORMAL;
    }

    // --- private helpers ---

    private static void checkNotNull(Field field, Object value) {
        if (!field.isAnnotationPresent(NotNull.class)) {
            return;
        }
        NotNull annotation = field.getAnnotation(NotNull.class);
        if (value == null) {
            throw new ValidationException(annotation.message() + " [field: " + field.getName() + "]");
        }
    }

    private static void checkMinLength(Field field, Object value) {
        if (!field.isAnnotationPresent(MinLength.class)) {
            return;
        }
        MinLength annotation = field.getAnnotation(MinLength.class);
        if (value instanceof String str && str.length() < annotation.value()) {
            throw new ValidationException(
                    annotation.message() + " [field: " + field.getName()
                    + ", minLength: " + annotation.value() + "]"
            );
        }
    }

    private static Object readField(Field field, Object target) {
        try {
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new ValidationException("Cannot access field: " + field.getName(), e);
        }
    }
}
