package com.learning.streams.revision;

import com.learning.streams.Employee;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class DepartmentSalaryStatistics {
    public static void main(String[] args) {}

    static Map<String, Double> getDepartmentSalaryStatistics() {
        List<Employee> employees = Employee.dummyEmployees();
        Comparator<Entry<String, Double>> avgSalaryComparator = Comparator.comparing(entry -> entry.getValue());
        return employees.stream()
                .filter(emp -> emp.isActive() && emp.getSalary() > 50000)
                .collect(Collectors.groupingBy(
                        emp -> emp.getDepartment(), Collectors.averagingDouble(emp -> emp.getSalary())))
                .entrySet()
                .stream()
                .sorted(avgSalaryComparator.reversed())
                .collect(Collectors.toMap(
                        entry -> entry.getKey(),
                        entry -> entry.getValue(),
                        (existing, replace) -> replace,
                        () -> new LinkedHashMap<>()));
    }
}
