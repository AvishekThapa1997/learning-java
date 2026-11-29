package com.learning.streams;

import java.util.List;

public class PeekExercise {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1, 2, 3, 4, 5);
        List<Integer> squareOfNums = null;
        nums.stream().peek(num -> System.out.println(num)).map(num -> num * num);
        System.out.println(squareOfNums);
    }
}
