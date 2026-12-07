package com.learning.streams.revision;

import com.learning.streams.Employee;
import java.util.Comparator;
import java.util.List;

public class EmployeeSalaryAnalysis {
    public static void main(String[] args) {
        List<Employee> result = getActiveEmployeesByDepartmentAndSalary();
        System.out.println(result);
    }

    static List<Employee> getActiveEmployeesByDepartmentAndSalary() {
        List<Employee> employees = Employee.dummyEmployees();
        return employees.stream()
                .filter(emp -> emp.isActive())
                .filter(emp -> emp.getSalary() > 50000)
                .filter(emp -> {
                    String department = emp.getDepartment();
                    return department.equals("Engineering") || department.equals("Finance");
                })
                .sorted(Comparator.<Employee>comparingDouble(emp -> emp.getSalary())
                        .reversed())
                .toList();
    }
}
