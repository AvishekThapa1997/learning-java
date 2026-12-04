package com.learning.streams.revision;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

enum OrderStatus {

    COMPLETED, PENDING, CANCELLED

}

record Order(long id, long customerId, OrderStatus status, List<OrderItem> items) {

    static List<Order> dummyOrders() {
        return List.of(
                new Order(1001, 501, OrderStatus.COMPLETED,
                        List.of(new OrderItem("Keyboard", "Accessories", 2, 2500),
                                new OrderItem("Mouse", "Accessories", 1, 1200),
                                new OrderItem("Monitor", "Displays", 1, 15000))),
                new Order(1002, 502, OrderStatus.COMPLETED,
                        List.of(new OrderItem("USB Hub", "Accessories", 1, 3000),
                                new OrderItem("Monitor", "Displays", 2, 14000))),
                new Order(1003, 501, OrderStatus.COMPLETED,
                        List.of(new OrderItem("Webcam", "Accessories", 2, 3500),
                                new OrderItem("Desk Lamp", "Workspace", 1, 1800))),
                new Order(1004, 503, OrderStatus.PENDING,
                        List.of(new OrderItem("Monitor", "Displays", 1, 15000),
                                new OrderItem("Keyboard", "Accessories", 1, 2000))),
                new Order(1005, 502, OrderStatus.COMPLETED,
                        List.of(new OrderItem("Desk Mat", "Workspace", 3, 700),
                                new OrderItem("Monitor Arm", "Workspace", 1, 4500))),
                new Order(1006, 504, OrderStatus.CANCELLED, List.of(new OrderItem("USB Hub", "Accessories", 4, 2800))));
    }
}

record OrderItem(String productName, String category, int quantity, double unitPrice) {
    @Override
    public final String toString() {
        String templateString = "OrderItem(productName = %s, category = %s, quantity = %d, unitPrice = %.2f)";
        return String.format(templateString, productName, category, quantity, unitPrice);
    }
}

record CategorySalesSummary(String category, long orderCount, long uniqueCustomerCount, long totalUnits,
        double totalRevenue) {
}

public class CategorySalesReport {

    public static void main(String[] args) {
        getSalesReport();
    }

    static Map<String, CategorySalesSummary> getSalesReport() {
        List<Order> orders = Order.dummyOrders();
        var result = orders.stream()
                .filter(order -> order.status() == OrderStatus.COMPLETED)
                .flatMap(order -> order.items().stream().map(orderItem -> Map.entry(order, orderItem)))
                .collect(Collectors.groupingBy(entry -> entry.getValue().category()))
                .entrySet()
                .stream()
                .collect(Collectors.teeing(Collectors.mapping(
                        entry -> entry.getValue().stream().map(orderLine -> orderLine.getKey().id()).distinct(),
                        Collectors.toList()),
                        Collectors
                                .mapping(
                                        entry -> entry.getValue().stream()
                                                .map(orderLine -> orderLine.getKey().customerId()).distinct(),
                                        Collectors.toList()),
                        (a,b) -> {
                            return  
                        }));
        // .map(entry -> {
        // List<Entry<Order, OrderItem>> orderLines = entry.getValue();
        // long uniqueOrderCount = orderLines.stream()
        // .mapToLong(orderLine -> orderLine.getKey().id())
        // .distinct()
        // .count();
        // long uniqueCustomerCount = orderLines.stream()
        // .mapToLong(orderLine -> orderLine.getKey().customerId())
        // .distinct()
        // .count();
        // int totalUnit = orderLines.stream().mapToInt(orderLine ->
        // orderLine.getValue().quantity()).sum();
        // double totalRevenue = orderLines.stream()
        // .mapToDouble(orderLine -> orderLine.getValue().quantity() *
        // orderLine.getValue().unitPrice())
        // .sum();
        // return new CategorySalesSummary(entry.getKey(), uniqueOrderCount,
        // uniqueCustomerCount, totalUnit,
        // totalRevenue);
        // })
        // .sorted(Comparator.<CategorySalesSummary>comparingDouble(CategorySalesSummary::totalRevenue)
        // .reversed()
        // .thenComparing(Comparator.comparing(CategorySalesSummary::category)))
        // .collect(Collectors.toMap(CategorySalesSummary::category,
        // Function.identity(),
        // (existing, replacement) -> existing, LinkedHashMap::new));

        return null;
    }

}
