package com.learning.streams.revision;

import com.learning.streams.User;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class YoungestActiveUserBySkill {
    public static void main(String[] args) {
        Map<String, User> youngestActiveUserBySkill = getYoungestActiveUserBySkill();
        System.out.println(youngestActiveUserBySkill);
    }

    static Map<String, User> getYoungestActiveUserBySkill() {
        List<User> users = User.dummyUsers();
        Comparator<User> ageComparator = Comparator.comparingInt(user -> user.getAge());
        Comparator<User> nameComparator = Comparator.comparing(user -> user.getName());
        Comparator<User> comparator = ageComparator.thenComparing(nameComparator);
        return users.stream()
                .filter(user -> user.isActive())
                .distinct()
                .flatMap(user -> user.getSkills().stream().map(skill -> Map.entry(skill, user)))
                .collect(Collectors.groupingBy(
                        entry -> entry.getKey(), Collectors.mapping(entry -> entry.getValue(), Collectors.toList())))
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue().size() >= 2)
                .collect(Collectors.toMap(
                        entry -> entry.getKey(),
                        entry -> entry.getValue().stream().min(comparator).orElseThrow()));
    }
}
