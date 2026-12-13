package com.learning.streams.revision;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class EmployeeDepartmentAnalytics {

    enum PerformanceRating {
        EXCELLENT,
        GOOD,
        AVERAGE,
        POOR
    }

    record Employee(String name, String department, int salary, PerformanceRating rating, List<String> skills) {
        static List<Employee> getEmployees() {
            return List.of(
                    new Employee(
                            "Alice",
                            "Engineering",
                            90000,
                            PerformanceRating.EXCELLENT,
                            List.of("Java", "Spring", "SQL")),
                    new Employee("Bob", "Engineering", 75000, PerformanceRating.GOOD, List.of("Java", "Docker")),
                    new Employee("Charlie", "Engineering", 65000, PerformanceRating.AVERAGE, List.of("Python", "SQL")),
                    new Employee("David", "HR", 55000, PerformanceRating.GOOD, List.of("Recruitment", "Communication")),
                    new Employee(
                            "Eva", "HR", 60000, PerformanceRating.EXCELLENT, List.of("Communication", "Analytics")),
                    new Employee("Frank", "Finance", 80000, PerformanceRating.POOR, List.of("Excel", "SQL")),
                    new Employee("Grace", "Finance", 85000, PerformanceRating.EXCELLENT, List.of("Excel", "Analytics")),
                    new Employee("Henry", "Finance", 70000, PerformanceRating.GOOD, List.of("Accounting", "Excel")));
        }
    }

    record DepartmentAnalytics(
            long employeeCount,
            double averageSalary,
            int highestSalary,
            long excellentPerformers,
            Set<String> distinctSkills) {}

    record ExcellentPerformersAndDistinctSkillSummary(long excellentPerformers, Set<String> distinctSkills) {}

    static Collector<Employee, ?, IntSummaryStatistics> summarizeSalary() {
        return Collectors.summarizingInt(Employee::salary);
    }

    static Collector<Employee, ?, Set<String>> toDistinctSkills() {
        return Collectors.flatMapping(
                emp -> emp.skills().stream(), Collectors.toSet());
    }

    static Collector<Employee, ?, Long> countExcelletEmployees() {
        return Collectors.filtering(emp -> emp.rating() == PerformanceRating.EXCELLENT, Collectors.counting());
    }

    static Collector<Employee, ?, ExcellentPerformersAndDistinctSkillSummary>
            toExcellentPerformersAndDistinctSkills() {
        return Collectors.teeing(
                countExcelletEmployees(), toDistinctSkills(), ExcellentPerformersAndDistinctSkillSummary::new);
    }

    static Collector<Employee, ?, DepartmentAnalytics> toDepartmentAnalytics() {
        return Collectors.teeing(
                summarizeSalary(),
                toExcellentPerformersAndDistinctSkills(),
                (salarySummarizer, excellentPerformersAndDistinctSkills) -> {
                    var excellentPerformers = excellentPerformersAndDistinctSkills.excellentPerformers();
                    var distinctSkills = excellentPerformersAndDistinctSkills.distinctSkills();
                    return new DepartmentAnalytics(
                            salarySummarizer.getCount(),
                            salarySummarizer.getAverage(),
                            salarySummarizer.getMax(),
                            excellentPerformers,
                            distinctSkills);
                });
    }

    public static void main(String[] args) {
        var result = generateDepartmentAnalytics();
        System.out.println(result);
    }

    static Map<String, DepartmentAnalytics> generateDepartmentAnalytics() {
        var employees = Employee.getEmployees();
        return employees.stream().collect(Collectors.groupingBy(Employee::department, toDepartmentAnalytics()));
    }
}
