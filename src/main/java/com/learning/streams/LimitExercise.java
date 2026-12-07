package com.learning.streams;

import java.util.Comparator;
import java.util.List;

public class LimitExercise {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5, 6, 7);
        List<User> users = User.dummyUsers();
        List<Integer> squareOfNums = nums.stream()
                .limit(2)
                .map(num -> {
                    System.out.println(String.format("Number is %d", num));
                    return num * num;
                })
                .toList();
        System.out.println(squareOfNums);
        long totalYoungUsers = users.stream().filter(user -> user.getAge() < 18).count();
        System.out.println(String.format("Total young users : %d", totalYoungUsers));
        Comparator<User> ageComparator = Comparator.comparing(user -> user.getAge());
        Comparator<User> nameComparator = Comparator.comparing(user -> user.getName());
        Comparator<User> nameLengthComparator =
                Comparator.comparing(user -> user.getName().length());

        Comparator<User> userComparator = ageComparator.thenComparing(nameLengthComparator.reversed());
        List<User> threeYoungestActiveUsers = users.stream()
                .filter(user -> user.getAge() < 18)
                .sorted(userComparator)
                .limit(3)
                .toList();
        System.out.println(threeYoungestActiveUsers);
    }
}
