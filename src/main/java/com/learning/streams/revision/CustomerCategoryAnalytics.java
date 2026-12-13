package com.learning.streams.revision;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

record CustomerOrder(String orderId, String customerName, List<CustomerCategoryAnalytics.OrderItem> items) {
    static List<CustomerOrder> orders = List.of(
            new CustomerOrder(
                    "ORD-101",
                    "Alice",
                    List.of(
                            new CustomerCategoryAnalytics.OrderItem("MacBook", "Electronics", 1),
                            new CustomerCategoryAnalytics.OrderItem("Mouse", "Accessories", 2),
                            new CustomerCategoryAnalytics.OrderItem("Keyboard", "Accessories", 1))),
            new CustomerOrder(
                    "ORD-102",
                    "Bob",
                    List.of(
                            new CustomerCategoryAnalytics.OrderItem("T-Shirt", "Fashion", 2),
                            new CustomerCategoryAnalytics.OrderItem("Shoes", "Fashion", 1))),
            new CustomerOrder(
                    "ORD-103",
                    "Alice",
                    List.of(
                            new CustomerCategoryAnalytics.OrderItem("Phone", "Electronics", 1),
                            new CustomerCategoryAnalytics.OrderItem("Chair", "Furniture", 1))),
            new CustomerOrder(
                    "ORD-104",
                    "Charlie",
                    List.of(
                            new CustomerCategoryAnalytics.OrderItem("Watch", "Accessories", 1),
                            new CustomerCategoryAnalytics.OrderItem("Laptop", "Electronics", 1))),
            new CustomerOrder(
                    "ORD-105",
                    "Bob",
                    List.of(new CustomerCategoryAnalytics.OrderItem("Table", "Furniture", 1))),
            new CustomerOrder("ORD-106", "Charlie", List.of()));
}

public class CustomerCategoryAnalytics {
    record OrderItem(String productName, String category, int quantity) {}

    public static void main(String[] args) {}

    static Map<String, Set<String>> generateCategoryWiseReport() {
        var customerOrders = CustomerOrder.orders;
        return customerOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.customerName(),
                        Collectors.flatMapping(
                                order -> order.items().stream(),
                                Collectors.mapping(OrderItem::category, Collectors.toSet()))));
    }
}
