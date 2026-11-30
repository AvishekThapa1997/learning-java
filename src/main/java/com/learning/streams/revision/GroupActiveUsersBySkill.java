package com.learning.streams.revision;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.learning.streams.User;

public class GroupActiveUsersBySkill {
    public static void main(String[] args) {
        var result = getActiveUsersBySkill();
        System.out.println(result);
    }

    static Map<String, List<String>> getActiveUsersBySkill() {
        var users = User.dummyUsers();

        var res = users.stream()
                .flatMap(user -> user.getSkills().stream()
                        .map(skill -> Map.entry(skill, user)))
                .collect(
                        Collectors.filtering(entry -> entry.getValue().isActive(),
                                Collectors.groupingBy(
                                        a -> a.getKey(),
                                        Collectors.mapping(
                                                entry -> entry.getValue().getName(),
                                                Collectors.toList()))));
        return res;
    }
}
