package com.learning.streams;

import java.util.Comparator;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CollectorsExercise {
        public static void main(String[] args) {
                List<User> users = User.dummyUsers();
                Map<Boolean, Long> userGroupBasedOnActiveStatus = users.stream()
                                .collect(Collectors.groupingBy(user -> user.isActive(), Collectors.counting()));
                System.out.println(userGroupBasedOnActiveStatus);
                Map<Boolean, List<String>> userNameBasedOnActiveStatus = users.stream()
                                .collect(Collectors.groupingBy(user -> user.isActive(),
                                                Collectors.filtering(user -> user.getAge() > 18,
                                                                Collectors.mapping(user -> user.getName(),
                                                                                Collectors.toList()))));
                List<String> allUserNames = users.stream()
                                .collect(Collectors.mapping(user -> user.getName().toUpperCase(), Collectors.toList()));
                List<User> activeUsers = users.stream()
                                .collect(Collectors.filtering(user -> user.isActive(), Collectors.toList()));
                Map<Boolean, Integer> totalAgeOfUserGroupBasedOnUserStatus = users.stream().collect(
                                Collectors.groupingBy(user -> user.isActive(),
                                                Collectors.summingInt(user -> user.getAge())));

                Map<Boolean, Double> avgAgeOfUserGroupBasedOnUserStatus = users.stream().collect(
                                Collectors.groupingBy(user -> user.isActive(),
                                                Collectors.averagingDouble(user -> user.getAge())));

                System.out.println(userNameBasedOnActiveStatus);
                System.out.println(allUserNames);
                System.out.println(totalAgeOfUserGroupBasedOnUserStatus);
                System.out.println(avgAgeOfUserGroupBasedOnUserStatus);
                Comparator<User> ageComparator = Comparator.comparing(user -> user.getAge());
                Map<Boolean, Optional<User>> oldestUserInGroup = users.stream()
                                .collect(Collectors.groupingBy(user -> user.isActive(),
                                                Collectors.maxBy(Comparator.comparingInt(user -> user.getAge()))));

                System.out.println("Partition By ================");
                Map<Boolean, List<String>> res1 = users.stream()
                                .collect(Collectors.partitioningBy(user -> user.isActive(),
                                                Collectors.mapping(user -> user.getName(), Collectors.toList())));
                Map<Boolean, Map<Boolean, List<User>>> userPartitionBasedOnActiveAndAgeType = users.stream()
                                .collect(Collectors.partitioningBy(user -> user.isActive(), Collectors
                                                .partitioningBy(user -> user.getAge() < 18, Collectors.toList())));

                Map<Boolean, Long> userCountBasedOnActiveStatusUsingPartitionBy = users.stream()
                                .collect(Collectors.partitioningBy(user -> user.isActive(), Collectors.counting()));
                System.out.println(userCountBasedOnActiveStatusUsingPartitionBy);
                System.out.println("User By Id using reduce ============");
                Map<Integer, User> userById = users.stream().reduce(new HashMap<Integer, User>(), (accum, curr) -> {
                        accum.putIfAbsent(curr.getId(), curr);
                        return accum;
                }, (a, b) -> {
                        HashMap<Integer, User> result = new HashMap<>();
                        result.putAll(a);
                        result.putAll(b);
                        return result;
                });
                System.out.println("User By Id using Collectors.Map ============");
                Map<Integer, User> userByIdUsingToMap = users.stream()
                                .collect(Collectors.toMap(user -> user.getId(), Function.identity(),
                                                (existing, replacement) -> {
                                                        return replacement;
                                                }));
                System.out.println(userByIdUsingToMap);

                System.out.println("Collectors.joining");

                String namesSeparatedByCommas = users.stream().map(user -> user.getName())
                                .collect(Collectors.joining(", ", "(", ")"));
                System.out.println(namesSeparatedByCommas);

                System.out.println("Summarizing Int");
                IntSummaryStatistics ageStatistics = users.stream()
                                .collect(Collectors.summarizingInt(user -> user.getAge()));

                System.out.println(ageStatistics.getAverage());
                System.out.println(ageStatistics.getCount());
                System.out.println(ageStatistics.getMax());
                System.out.println(ageStatistics.getMin());
                System.out.println(ageStatistics.getSum());
                System.out.println("Summarizing Int End");
                ageStatistics.andThen((num) -> System.out.println(num));

        }
}
