package com.learning.method_referrence;

import java.util.List;

public class MethodReferenceExercise {
    public static void main(String[] args) {
        List<Integer> nums = List.of(-10, 20, -30, 40);
        List<Integer> abs = nums.stream().map(Math::abs).toList();

        List<String> names = List.of("Rahul", "Priya", "Amit");

        List<String> uppercase = names.stream().map(String::toUpperCase).toList();
    }
}
