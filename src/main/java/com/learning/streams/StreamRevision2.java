package com.learning.streams;

import java.util.ArrayList;
import java.util.List;

public class StreamRevision2 {
    public static void main(String[] args) {
        List<User> users = User.dummyUsers();
        List<String> activeUserBetweenAge20And30 = users.stream()
                .filter(user -> user.isActive())
                .filter(user -> {
                    int age = user.getAge();
                    return age >= 20 && age <= 30;
                })
                .map(user -> user.getName().toUpperCase())
                .toList();
        System.out.println(activeUserBetweenAge20And30);

        String firstInActiveUserAboveAge25 = users.stream()
                .filter(user -> !user.isActive() && user.getAge() > 25)
                .findFirst()
                .map(user -> user.getName())
                .orElse("Not Found");
        System.out.println(String.format("First inactive user above age 25: %s", firstInActiveUserAboveAge25));

        boolean isEveryActiveUserAnAdult =
                users.stream().filter(user -> user.isActive()).allMatch(user -> user.getAge() >= 18);
        System.out.println(String.format("Is Every Active User An Adult : %b", isEveryActiveUserAnAdult));

        int totalAgeOfActiveUsers = users.stream()
                .filter(user -> user.isActive())
                .map(user -> user.getAge())
                .reduce(0, (accum, curr) -> accum + curr);
        System.out.println(String.format("Total age of active users: %d", totalAgeOfActiveUsers));

        List<Integer> nums = List.of(1, 2, 3, 4);
        int productOfAllSums = nums.stream().reduce(1, (accum, curr) -> accum * curr);

        System.out.println(String.format("Product of all numbers : %d", productOfAllSums));

        boolean anyUserOlderThanAge40 = users.stream().anyMatch(user -> {
            System.out.println(user.getName());
            return user.getAge() > 40;
        });

        System.out.println(String.format("Any user older than age 40: %b", anyUserOlderThanAge40));

        boolean areAllActiveUsers = users.stream().allMatch(user -> user.isActive());
        boolean _areAllActiveUsers = (new ArrayList<User>()).stream().allMatch(user -> user.isActive());

        System.out.println(String.format("On non empty list , are all active users : %b", areAllActiveUsers));
        System.out.println(String.format("On empty list , are all active users : %b", _areAllActiveUsers));
    }
}
