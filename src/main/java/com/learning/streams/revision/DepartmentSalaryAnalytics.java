package com.learning.streams.revision;

import com.learning.streams.Employee;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

class DepartmentSalaryAnalyticsDTO {
    private final long employees;

    private final double totalSalary;

    private final double averageSalary;

    public double getAverageSalary() {
        return averageSalary;
    }

    private final double minSalary;

    private final double maxSalary;

    public DepartmentSalaryAnalyticsDTO(
            long employees, double totalSalary, double averageSalary, double minSalary, double maxSalary) {
        this.employees = employees;
        this.totalSalary = totalSalary;
        this.averageSalary = averageSalary;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }

    static DepartmentSalaryAnalyticsDTO createAnalyticDTO(
            long employees, double totalSalary, double averageSalary, double minSalary, double maxSalary) {
        return new DepartmentSalaryAnalyticsDTO(employees, totalSalary, averageSalary, minSalary, maxSalary);
    }

    @Override
    public String toString() {
        String departmentAnalyticsTemp = """
                {
                    "count": %d,
                    "total": %.2f,
                    "average": %.2f,
                    "min": %.2f,
                    "max": %.2f
                }
                """;
        return String.format(
                departmentAnalyticsTemp,
                this.employees,
                this.totalSalary,
                this.averageSalary,
                this.minSalary,
                this.maxSalary);
    }
}

public class DepartmentSalaryAnalytics {
    public static void main(String[] args) {
        Map<String, DepartmentSalaryAnalyticsDTO> result = getDepartmentSalaryAnalytics();
        System.out.println(result);
    }

    static Map<String, DepartmentSalaryAnalyticsDTO> getDepartmentSalaryAnalytics() {
        List<Employee> employees = Employee.dummyEmployees();
        return employees.stream()
                .filter(Employee::isActive)
                .filter(emp -> emp.getSalary() > 50000)
                .collect(Collectors.groupingBy(
                        Employee::getDepartment, Collectors.summarizingDouble(Employee::getSalary)))
                .entrySet()
                .stream()
                .map(entry -> {
                    DoubleSummaryStatistics salarySummaryStatics = entry.getValue();
                    DepartmentSalaryAnalyticsDTO departmentSalaryAnalyticDTO =
                            DepartmentSalaryAnalyticsDTO.createAnalyticDTO(
                                    salarySummaryStatics.getCount(),
                                    salarySummaryStatics.getSum(),
                                    salarySummaryStatics.getAverage(),
                                    salarySummaryStatics.getMin(),
                                    salarySummaryStatics.getMax());
                    return Map.entry(entry.getKey(), departmentSalaryAnalyticDTO);
                })
                .sorted(Comparator.<Entry<String, DepartmentSalaryAnalyticsDTO>>comparingDouble(
                                entry -> entry.getValue().getAverageSalary())
                        .reversed()
                        .thenComparing(entry -> entry.getKey()))
                .collect(Collectors.toMap(
                        Entry::getKey, Entry::getValue, (existing, replacement) -> existing, LinkedHashMap::new));
    }
}
