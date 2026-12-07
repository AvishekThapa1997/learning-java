package com.learning.streams.revision;

import com.learning.streams.Customer;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class CustomerMonthlyAnalysis {
    public static void main(String[] args) {}

    static Map<String, Integer> getCustomerMonthlyAnalysis() {
        List<Customer> customers = Customer.dummyCustomers();

        return customers.stream()
                .filter(Customer::isActive)
                .filter(customer -> customer.getPurchaseAmounts().size() >= 3)
                .map(customer -> Map.entry(
                        customer.getName(),
                        customer.getPurchaseAmounts().stream()
                                .mapToInt(amt -> amt)
                                .sum()))
                .sorted(Comparator.<Entry<String, Integer>>comparingInt(Entry::getValue)
                        .reversed()
                        .thenComparing(Entry::getKey))
                .collect(Collectors.toMap(
                        Entry::getKey, Entry::getValue, (existing, replace) -> existing, () -> new LinkedHashMap<>()));
    }
}
