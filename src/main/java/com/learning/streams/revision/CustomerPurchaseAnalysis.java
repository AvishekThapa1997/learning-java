package com.learning.streams.revision;

import com.learning.streams.Customer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CustomerPurchaseAnalysis {
    public static void main(String[] args) {}

    static Map<String, Integer> getCustomerPurchaseAnalysis() {
        List<Customer> customers = Customer.dummyCustomers();
        return customers.stream()
                .filter(customer ->
                        customer.isActive() && customer.getPurchaseAmounts().size() >= 3)
                .map(customer -> Map.entry(
                        customer.getName(),
                        customer.getPurchaseAmounts().stream()
                                .mapToInt(amt -> amt)
                                .sum()))
                .sorted((a, b) -> {
                    return Integer.compare(b.getValue(), a.getValue());
                })
                .collect(Collectors.toMap(
                        entry -> entry.getKey(),
                        entry -> entry.getValue(),
                        (existing, replacement) -> replacement,
                        () -> new LinkedHashMap<>()));
    }
}
