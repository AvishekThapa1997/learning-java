package com.learning.streams.revision;

import com.learning.streams.User;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UsersByAgeRange {
    public static void main(String[] args) {
        Map<String, Long> userRanges = getUsersByRange();
        System.out.println(userRanges);
    }

    private static String getUserAgeCategory(int age) {
        if (age >= 18 && age < 26) {
            return "Young";
        }
        if (age >= 26 && age < 36) {
            return "Adult";
        }
        return "Senior";
    }

    static Map<String, Long> getUsersByRange() {
        List<User> users = User.dummyUsers();
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("Young", 0L);
        result.put("Adult", 0L);
        result.put("Senior", 0L);
        var counts = users.stream()
                .filter(user -> user.isActive())
                .collect(Collectors.groupingBy(user -> getUserAgeCategory(user.getAge()), Collectors.counting()));
        result.putAll(counts);
        return result;
    }
}
