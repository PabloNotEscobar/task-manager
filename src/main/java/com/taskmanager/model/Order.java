package com.taskmanager.model;

import com.taskmanager.annotation.MinLength;
import com.taskmanager.annotation.NotNull;
import com.taskmanager.annotation.OrderType;

import java.util.Objects;

/**
 * Represents a warehouse/delivery order.
 */
public class Order {

    @NotNull(message = "Order ID cannot be null")
    private String id;

    @OrderType
    private OrderPriority priority;

    @NotNull(message = "Description cannot be null")
    @MinLength(value = 3, message = "Description must be at least 3 characters")
    private String description;

    private OrderStatus status;

    public Order(String id, OrderPriority priority, String description) {
        this.id = id;
        this.priority = priority;
        this.description = description;
        this.status = OrderStatus.NEW;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public OrderPriority getPriority() {
        return priority;
    }

    public void setPriority(OrderPriority priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", priority=" + priority +
                ", description='" + description + '\'' +
                ", status=" + status +
                '}';
    }
}
