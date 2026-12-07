package com.learning.streams;

import java.util.List;

public class Employee {
    private final int id;

    private final String name;

    private final String department;

    private final double salary;

    private final boolean active;

    public Employee(int id, String name, String department, double salary, boolean active) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public double getSalary() {
        return salary;
    }

    public boolean isActive() {
        return active;
    }

    public static List<Employee> dummyEmployees() {
        return List.of(
                new Employee(1, "Rahul", "Engineering", 85000.50, true),
                new Employee(2, "Priya", "Finance", 65000.75, true),
                new Employee(3, "Amit", "HR", 45000.25, true),
                new Employee(4, "Sneha", "Engineering", 55000.80, false),
                new Employee(5, "Vikash", "Finance", 75000.60, true),
                new Employee(6, "Neha", "Engineering", 95000.90, true),
                new Employee(7, "Rohan", "Marketing", 60000.40, true),
                new Employee(8, "Anjali", "Engineering", 48000.35, true),
                new Employee(9, "Karan", "Finance", 90000.85, false),
                new Employee(10, "Pooja", "Finance", 58000.55, true),
                new Employee(11, "Sourav", "Engineering", 72000.70, true),
                new Employee(12, "Meera", "HR", 80000.95, true));
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Employee emp)) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        return this.id == emp.id;
    }

    @Override
    public int hashCode() {
        return this.id;
    }

    @Override
    public String toString() {
        String empTemp = "Employee (id = %d, name = %s, department = %s, salary = %.2f, active = %b)";
        return String.format(empTemp, this.id, this.name, this.department, this.salary, this.active);
    }
}
