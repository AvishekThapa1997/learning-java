package com.learning.streams.revision;

import com.learning.streams.User;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MostFrequentActiveUserSkills {
    public static void main(String[] args) {
        Map<String, Long> mostFrequentActiveUserSkills = getMostFrequentActiveUserSkills();
        System.out.println(mostFrequentActiveUserSkills);
    }

    static Map<String, Long> getMostFrequentActiveUserSkills() {
        List<User> users = User.dummyUsers();
        Comparator<java.util.Map.Entry<String, Long>> countComparator =
                Comparator.comparingLong(entry -> entry.getValue());
        Comparator<java.util.Map.Entry<String, Long>> skillNameComparator =
                Comparator.comparing(entry -> entry.getKey());
        Comparator<java.util.Map.Entry<String, Long>> comparator =
                countComparator.reversed().thenComparing(skillNameComparator);
        Map<String, Long> result = new LinkedHashMap<>();
        return users.stream()
                .distinct()
                .filter(user -> user.isActive())
                .flatMap(user -> user.getSkills().stream())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() >= 3)
                .sorted(comparator)
                .collect(Collectors.toMap(
                        entry -> entry.getKey(),
                        entry -> entry.getValue(),
                        (existing, replacement) -> existing,
                        () -> new LinkedHashMap<String, Long>()));
    }
}
