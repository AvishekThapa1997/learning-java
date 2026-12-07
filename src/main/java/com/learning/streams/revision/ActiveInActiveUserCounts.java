package com.learning.streams.revision;

import com.learning.streams.User;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ActiveInActiveUserCounts {
    public static void main(String[] args) {
        var result = getActiveInActiveUserCounts();
        System.out.println(result);
    }

    static Map<Boolean, Long> getActiveInActiveUserCounts() {
        List<User> users = User.dummyUsers();
        return users.stream().collect(Collectors.partitioningBy(user -> user.isActive(), Collectors.counting()));
    }
}
