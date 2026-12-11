package com.learning.streams.revision;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;

enum OrderStatus {
    COMPLETED,
    CANCELLED,
    PENDING
}

record Purchase(String customer, String category, OrderStatus status, double amount) {
    static List<Purchase> purchases = List.of(
            new Purchase("Alice", "Electronics", OrderStatus.COMPLETED, 1200),
            new Purchase("Alice", "Books", OrderStatus.COMPLETED, 300),
            new Purchase("Alice", "Electronics", OrderStatus.CANCELLED, 800),
            new Purchase("Bob", "Clothing", OrderStatus.COMPLETED, 700),
            new Purchase("Bob", "Books", OrderStatus.PENDING, 200),
            new Purchase("Bob", "Clothing", OrderStatus.COMPLETED, 500),
            new Purchase("Charlie", "Electronics", OrderStatus.CANCELLED, 1500),
            new Purchase("Charlie", "Books", OrderStatus.PENDING, 400),
            new Purchase("David", "Books", OrderStatus.COMPLETED, 250),
            new Purchase("David", "Electronics", OrderStatus.COMPLETED, 1800));
}

record CustomerPurchaseSummary(
        long totalPurchases,
        long completedPurchases,
        long nonCompletedPurchases,
        double completedRevenue,
        Set<String> categories,
        double averageCompletedAmount) {}
/*
    Customer
        - Total Number of Purchase

        - Number of Completed Purchases
        - Total revenue from Completed Purchase
        - Distince categories purchases through completed purchases
        - Average amount of completed purchases

        - Number of Non Completed purchases

    groupingBy
        - purchase.customer,
        - teeing
            - teeing
                - Total Number of Purchase
                - Number of Non Completed purchases
                - merger () -> {}
            - teeing
                -teeing
                    - Number of Completed Purchases
                    - DoubleAmountSummarizer
                        - Total revenue from Completed Purchase
                        - Average revenue
                    - merger () -> {}
                - Distince categories purchases through completed purchases
                - merger () -> {}
            - merger () -> {}




*/

public class CustomerPurchaseAnalytics {

    public static void main(String[] args) {
        var result = generateCustomerPurchaseAnalysisReport();
        System.out.println(result);
    }

    static BiFunction<Long, Entry<DoubleSummaryStatistics, Set<String>>, CustomerPurchaseSummary>
            customerPurchaseSummaryMerger() {
        return (totalPurchases, amountSummarizerWithCategories) -> {
            var completedAmountStatistics = amountSummarizerWithCategories.getKey();
            var categories = amountSummarizerWithCategories.getValue();
            var completedPurchases = completedAmountStatistics.getCount();
            var revenue = completedAmountStatistics.getSum();
            var averageCompletedAmount = completedAmountStatistics.getAverage();
            var nonCompletedPurchases = totalPurchases - completedPurchases;
            return new CustomerPurchaseSummary(
                    totalPurchases,
                    completedPurchases,
                    nonCompletedPurchases,
                    revenue,
                    categories,
                    averageCompletedAmount);
        };
    }

    static Collector<Purchase, ?, Entry<DoubleSummaryStatistics, Set<String>>> toCompletedPurchaseMetrics() {
        return Collectors.teeing(
                Collectors.summarizingDouble(Purchase::amount),
                Collectors.mapping(Purchase::category, Collectors.toSet()),
                (completedAmountStatistics, categories) -> {
                    return Map.entry(completedAmountStatistics, categories);
                });
    }

    static Map<String, CustomerPurchaseSummary> generateCustomerPurchaseAnalysisReport() {
        var purchases = Purchase.purchases;

        return purchases.stream()
                .collect(Collectors.groupingBy(
                        Purchase::customer,
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.filtering(
                                        purchase -> purchase.status() == OrderStatus.COMPLETED,
                                        toCompletedPurchaseMetrics()),
                                customerPurchaseSummaryMerger())));
    }
}
