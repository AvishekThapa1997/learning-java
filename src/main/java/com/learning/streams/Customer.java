package com.learning.streams;

import java.util.List;

public class Customer {
    private int id;

    private String name;

    private String city;

    private List<Integer> purchaseAmounts;

    private boolean active;

    public Customer(int id, String name, String city, List<Integer> purchaseAmounts, boolean active) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.purchaseAmounts = purchaseAmounts;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return this.id;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Customer customer)) {
            return false;
        }
        if (this == customer) {
            return true;
        }
        return this.id == customer.id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public List<Integer> getPurchaseAmounts() {
        return purchaseAmounts;
    }

    public boolean isActive() {
        return active;
    }

    public static List<Customer> dummyCustomers() {
        return List.of(
                new Customer(1, "Rahul", "Bhubaneswar", List.of(2500, 3000, 4500, 2000), true),
                new Customer(2, "Priya", "Delhi", List.of(1500, 2000, 2500), true),
                new Customer(3, "Amit", "Mumbai", List.of(4000, 3500, 5000), false),
                new Customer(4, "Sneha", "Bangalore", List.of(5000, 4500, 3000, 2000), true),
                new Customer(5, "Vikash", "Bhubaneswar", List.of(2000, 2500), true),
                new Customer(6, "Neha", "Hyderabad", List.of(6000, 5000, 4000), true),
                new Customer(7, "Rohan", "Delhi", List.of(1000, 1500, 2000, 2500), true),
                new Customer(8, "Anjali", "Mumbai", List.of(7000, 4000, 3500), true),
                new Customer(9, "Karan", "Pune", List.of(5000, 6000, 3000), false),
                new Customer(10, "Pooja", "Bangalore", List.of(4500, 3500, 3000, 2500), true),
                new Customer(11, "Sourav", "Bhubaneswar", List.of(3000, 4000, 5000), true),
                new Customer(12, "Meera", "Hyderabad", List.of(2000, 3000, 4000), true));
    }
}
