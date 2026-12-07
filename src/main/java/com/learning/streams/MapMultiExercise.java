package com.learning.streams;

import java.util.List;

public class MapMultiExercise {
    public static void main(String[] args) {
        var skillList = getSkillsStartingWithJava();
        System.out.println(skillList);
    }

    static List<String> getSkillsStartingWithJava() {
        List<User> users = User.dummyUsers();
        return users.stream()
                .flatMap(user -> user.getSkills().stream().filter(skill -> skill.startsWith("Java")))
                .toList();
    }
}
