package com.learning.streams;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class FlatMapExercise {
        public static void main(String[] args) {
                List<List<String>> departments = List.of(
                                List.of("Rahul", "Amit"),
                                List.of("John", "David"),
                                List.of("Priya", "Sneha"));
                List<User> users = User.dummyUsers();

                List<String> employees = departments.stream().flatMap(departmentsList -> departmentsList.stream())
                                .toList();

                List<String> skills = users.stream().flatMap(user -> user.getSkills().stream()).toList();
                System.out.println(skills);

                Stream<Stream<String>> streams = users.stream().map(user -> user.getSkills().stream());

                List<List<Integer>> numbers = List.of(
                                List.of(1, 2, 3, 4),
                                List.of(5, 6, 7, 8),
                                List.of(9, 10, 11, 12));

                List<Integer> nums = numbers.stream().flatMap(numList -> numList.stream()).filter(num -> num % 2 == 0)
                                .map(num -> num * num).toList();
                System.out.println(nums);

                // Without flatMap nesting example
                List<String> res = users.stream().map(user -> user.getSkills().stream())
                                .map(skillStream -> skillStream.map(skill -> skill).toList()).toList().stream()
                                .reduce(new ArrayList<String>(), (accum, curr) -> {
                                        accum.addAll(curr);
                                        return accum;
                                });

                List<String> activeUserSkills = users.stream().filter(user -> user.isActive())
                                .flatMap(user -> user.getSkills().stream()).distinct().toList();
                Map<String, Integer> _res = users.stream().flatMap(user -> user.getSkills().stream()).reduce(
                                new HashMap<String, Integer>(),
                                (accum, curr) -> {
                                        accum.compute(curr, (key, value) -> {
                                                return value == null ? 1 : value + 1;
                                        });
                                        return accum;
                                }, (a, b) -> {
                                        HashMap<String, Integer> result = new HashMap<String, Integer>(a);
                                        b.forEach((key, value) -> {
                                                result.compute(key, (k, v) -> (v == null ? 0 : v) + value);
                                        });
                                        return result;
                                });
                System.out.println(_res);

                List<String> skillsOfUsersAboveAge30 = users.stream().filter(user -> user.getAge() > 30)
                                .flatMap(user -> user.getSkills().stream()).toList();

                Map<String, Set<String>> skillsGroupByActiveStatus = users.stream()
                                .reduce(new HashMap<String, Set<String>>(), (accum, currUser) -> {
                                        String statusKey = currUser.isActive() ? "ACTIVE" : "INACTIVE";
                                        accum.compute(statusKey, (key, value) -> {
                                                Set<String> currResult = value == null ? new LinkedHashSet<>() : value;
                                                currResult.addAll(currUser.getSkills());
                                                return currResult;
                                        });
                                        return accum;
                                }, (x, y) -> {
                                        HashMap<String, Set<String>> result = new HashMap<>(x);
                                        y.forEach((key, val) -> {
                                                result.compute(key, (k, v) -> {
                                                        Set<String> currResult = new LinkedHashSet<>(val);
                                                        if (v == null) {
                                                                return currResult;
                                                        }
                                                        currResult.addAll(v);
                                                        return currResult;
                                                });
                                        });
                                        return result;
                                });

                System.out.println("========");
                System.out.println(skillsGroupByActiveStatus);

        }
}
