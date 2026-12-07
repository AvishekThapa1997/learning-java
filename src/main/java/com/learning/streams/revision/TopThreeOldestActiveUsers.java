package com.learning.streams.revision;

import com.learning.streams.User;
import java.util.Comparator;
import java.util.List;

public class TopThreeOldestActiveUsers {
    public static void main(String[] args) {
        List<User> topThreeOldestUsers = getTopThreeOldestActiveUsers();
        System.out.println(topThreeOldestUsers);
    }

    static List<User> getTopThreeOldestActiveUsers() {
        List<User> users = User.dummyUsers();
        Comparator<User> ageComparator = Comparator.comparingInt(user -> user.getAge());
        Comparator<User> nameComparator = Comparator.comparing(user -> user.getName());
        Comparator<User> userComparator = ageComparator.reversed().thenComparing(nameComparator);
        return users.stream()
                .filter(user -> user.isActive())
                .distinct()
                .sorted(userComparator)
                .limit(3)
                .toList();
    }
}
