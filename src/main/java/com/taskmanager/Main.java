package com.taskmanager;

import com.taskmanager.service.OrderProcessor;


public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Task Manager — Multithreaded Order Processing System ===\n");

        OrderProcessor processor = new OrderProcessor();
        processor.start();
        processor.awaitCompletion();
    }
}
