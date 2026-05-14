package com.taskmanager.util;

import com.taskmanager.annotation.OrderType;
import com.taskmanager.annotation.Validate;
import com.taskmanager.exception.ValidationException;
import com.taskmanager.model.Order;
import com.taskmanager.model.OrderPriority;

import java.lang.reflect.Field;


public class OrderValidator {

    private OrderValidator() {
    }


    public static void validate(Order order) {
        if (order == null) {
            throw new ValidationException("Order cannot be null");
        }

        for (Field field : order.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(Validate.class)) {
                continue;
            }

            field.setAccessible(true);
            Validate validate = field.getAnnotation(Validate.class);

            Object value;
            try {
                value = field.get(order);
            } catch (IllegalAccessException e) {
                throw new ValidationException("Cannot access field: " + field.getName(), e);
            }

            if (validate.notNull() && value == null) {
                throw new ValidationException(
                        validate.message() + " [field: " + field.getName() + "]"
                );
            }

            if (value instanceof String str && str.length() < validate.minLength()) {
                throw new ValidationException(
                        validate.message() + " [field: " + field.getName() + ", minLength: " + validate.minLength() + "]"
                );
            }
        }
    }


    public static OrderPriority getOrderPriority(Order order) {
        if (order == null) {
            return OrderPriority.NORMAL;
        }

        for (Field field : order.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(OrderType.class)) {
                continue;
            }

            field.setAccessible(true);
            try {
                Object value = field.get(order);
                if (value instanceof OrderPriority priority) {
                    return priority;
                }
            } catch (IllegalAccessException e) {
            }
        }

        return OrderPriority.NORMAL;
    }
}
