package com.learning.streams.revision;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collector;
import java.util.stream.Collectors;

record Purchase(
        String customer,
        String category,
        CustomerPurchaseAnalytics.OrderStatus status,
        double amount) {
    static List<Purchase> purchases = List.of(
            new Purchase("Alice", "Electronics", CustomerPurchaseAnalytics.OrderStatus.COMPLETED, 1200),
            new Purchase("Alice", "Books", CustomerPurchaseAnalytics.OrderStatus.COMPLETED, 300),
            new Purchase("Alice", "Electronics", CustomerPurchaseAnalytics.OrderStatus.CANCELLED, 800),
            new Purchase("Bob", "Clothing", CustomerPurchaseAnalytics.OrderStatus.COMPLETED, 700),
            new Purchase("Bob", "Books", CustomerPurchaseAnalytics.OrderStatus.PENDING, 200),
            new Purchase("Bob", "Clothing", CustomerPurchaseAnalytics.OrderStatus.COMPLETED, 500),
            new Purchase("Charlie", "Electronics", CustomerPurchaseAnalytics.OrderStatus.CANCELLED, 1500),
            new Purchase("Charlie", "Books", CustomerPurchaseAnalytics.OrderStatus.PENDING, 400),
            new Purchase("David", "Books", CustomerPurchaseAnalytics.OrderStatus.COMPLETED, 250),
            new Purchase("David", "Electronics", CustomerPurchaseAnalytics.OrderStatus.COMPLETED, 1800));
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
    enum OrderStatus {
        COMPLETED,
        CANCELLED,
        PENDING
    }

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
                Map::entry);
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
