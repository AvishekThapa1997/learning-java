package com.learning.streams;

import java.util.Comparator;
import java.util.List;

public class SortedExercise {
    public static void main(String[] args) {
        List<User> users = User.dummyUsers();
        List<User> sortedUsersByAge = users.stream()
                .sorted((user1, user2) -> Integer.compare(user1.getAge(), user2.getAge()))
                .toList();
        List<User> sortedUserByInDescendingOrder = users.stream()
                .sorted((user1, user2) -> Integer.compare(user2.getAge(), user1.getAge()))
                .toList();
        List<User> multipleCriteriaSorting = users.stream()
                .sorted((user1, user2) -> {
                    int ageSortVal = Integer.compare(user1.getAge(), user2.getAge());
                    return ageSortVal == 0 ? user1.getName().compareTo(user2.getName()) : ageSortVal;
                })
                .toList();
        Comparator<User> ageComparatorInAscendingOrder = Comparator.comparing(user -> user.getAge());
        Comparator<User> ageComparatorDescedningOrder = ageComparatorInAscendingOrder.reversed();
        Comparator<User> nameComparatorInAscendingOrder = Comparator.comparing(user -> user.getName());

        Comparator<User> ageAndNameComparator =
                ageComparatorDescedningOrder.thenComparing(nameComparatorInAscendingOrder);

        List<User> _sortedUsersByAge =
                users.stream().sorted(ageComparatorInAscendingOrder).toList();
        List<User> _sortedUsersByAgeInDescendingOrder =
                users.stream().sorted(ageComparatorDescedningOrder).toList();
        List<User> _multipleCriteriaSorting =
                users.stream().sorted(ageAndNameComparator).toList();

        Comparator<User> activeUserComparator = Comparator.comparing(user -> user.isActive() ? 0 : 1);
        Comparator<User> sortUser = activeUserComparator
                .thenComparing(ageComparatorDescedningOrder)
                .thenComparing(nameComparatorInAscendingOrder);
        List<User> sortedUsers = users.stream().sorted(sortUser).toList();
    }
}
