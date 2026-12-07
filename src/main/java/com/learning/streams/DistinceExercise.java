package com.learning.streams;

import java.util.List;

public class DistinceExercise {
    public static void main(String[] args) {
        List<User> users = User.dummyUsers();
        List<User> uniqueUsers = users.stream().distinct().toList();
        System.out.println(uniqueUsers);
    }
}
