package com.learning.streams;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public class PrimitiveStream {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7);
        Supplier<IntStream> intStream = () -> nums.stream().mapToInt(num -> num);
        IntSummaryStatistics intSummaryStatistics = intStream.get().summaryStatistics();
        System.out.println("-----------INT STREAM--------");
        int sum = intStream.get().sum();
        int max = intStream.get().max().orElse(-1);
        int min = intStream.get().min().orElse(-1);
        double average = intStream.get().average().orElse(0.0);
        System.out.println(String.format("Sum :%s\nMax : %d\nMin :%d\nAverage: %.2f", sum, max, min, average));
        IntStream range = IntStream.range(1, 10);
        IntStream rangeClose = IntStream.rangeClosed(1, 10);

        System.out.println("-----------INT SUMMARY--------");
        long statSum = intSummaryStatistics.getSum();
        int statMax = intSummaryStatistics.getMax();
        int statMin = intSummaryStatistics.getMin();
        double statAverage = intSummaryStatistics.getAverage();
        System.out.println(
                String.format("Sum :%s\nMax : %d\nMin :%d\nAverage: %.2f", statSum, statMax, statMin, statAverage));

        List<String> labels = IntStream.rangeClosed(1, 5)
                .mapToObj(number -> "Product-" + number)
                .toList();

        System.out.println(labels);
    }
}
