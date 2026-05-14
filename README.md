# Task Manager — Multithreaded Order Processing System

Консольное приложение, имитирующее работу склада/службы доставки с многопоточной обработкой заказов.


## Структура проекта

```
src/
├── main/java/com/taskmanager/
│   ├── Main.java                        # Точка входа
│   ├── annotation/
│   │   ├── OrderType.java               # Аннотация типа заказа
│   │   └── Validate.java                # Аннотация валидации полей
│   ├── exception/
│   │   └── ValidationException.java     # Исключение валидации
│   ├── model/
│   │   ├── Order.java                   # Модель заказа
│   │   ├── OrderPriority.java           # Приоритет: URGENT / NORMAL
│   │   └── OrderStatus.java             # Статус: NEW / PROCESSING / DONE
│   ├── service/
│   │   ├── OrderProducer.java           # Поток-производитель заказов
│   │   ├── OrderConsumer.java           # Поток-обработчик заказов
│   │   └── OrderProcessor.java          # Управление потоками (ExecutorService)
│   └── util/
│       └── OrderValidator.java          # Валидация через рефлексию
└── test/java/com/taskmanager/
    ├── model/OrderTest.java
    ├── service/
    │   ├── OrderProducerTest.java
    │   ├── OrderConsumerTest.java
    │   └── OrderProcessorTest.java
    └── util/OrderValidatorTest.java
```

## Как запустить

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.taskmanager.Main"
```

## Как запустить тесты

```bash
mvn clean test
```
