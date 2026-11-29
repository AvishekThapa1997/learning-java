package com.learning.streams;

import java.util.List;

public class User {
    private int id;
    private String name;
    private int age;
    private boolean active;
    private List<String> skills;

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public User(List<String> skills) {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public User(int id, String name, int age, boolean active, List<String> skills) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.active = active;
        this.skills = skills;
    }

    @Override
    public int hashCode() {
        System.out.println("Executing Hashcode");
        return this.id;
    }

    @Override
    public String toString() {
        String temp = "User (id = %d, name = %s, age = %d, active = %b)";
        return String.format(temp, this.id, this.name, this.age, this.active);
    }

    @Override
    public boolean equals(Object obj) {
        System.out.println("Executing Equals");
        if (this == obj) {
            return true;
        }
        // Java 16 onwards
        if (!(obj instanceof User user)) {
            return false;
        }

        // Before java 16
        /*
         * if (!(obj instanceof User user)) {
         * return false;
         * }
         * User user = (User)obj;
         */

        return this.id == user.id;
    }

    public static List<User> dummyUsers() {
        return List.of(
                new User(1, "Rahul", 29, true, List.of("Java", "Spring Boot")),
                new User(2, "Amit", 24, true, List.of("React", "JavaScript")),
                new User(3, "John", 35, false, List.of("Python", "FastAPI")),

                // Consecutive users below 18
                new User(16, "Aryan", 15, true, List.of("Java", "Python")),
                new User(17, "Ishita", 17, false, List.of("HTML", "CSS")),
                new User(18, "Kabir", 16, true, List.of("JavaScript", "React")),

                new User(4, "Priya", 27, true, List.of("Java", "Microservices")),
                new User(5, "David", 19, false, List.of("Node.js", "Express")),
                new User(6, "Sneha", 31, true, List.of("React", "TypeScript")),

                // Non-consecutive user below 18
                new User(19, "Ananya", 14, false, List.of("Python", "Django")),

                new User(7, "Rohit", 28, true, List.of("Java", "Docker")),
                new User(8, "Neha", 42, false, List.of("Python", "Django")),

                // Another consecutive pair
                new User(20, "Aditya", 12, true, List.of("C++", "Linux")),
                new User(21, "Diya", 17, true, List.of("Angular", "RxJS")),

                new User(9, "Karan", 23, true, List.of("Node.js", "MongoDB")),
                new User(10, "Anjali", 26, true, List.of("Java", "Spring Boot")),

                // Duplicate IDs
                new User(1, "Rahul Updated", 30, false, List.of("Kubernetes", "AWS")),
                new User(3, "John Updated", 36, true, List.of("Go", "PostgreSQL")),
                new User(5, "David Updated", 20, true, List.of("Redis", "Kafka")),
                new User(7, "Rohit Updated", 29, false, List.of("Terraform", "AWS")),
                new User(10, "Anjali Updated", 27, false, List.of("GraphQL", "Next.js")),

                new User(11, "Vikash", 33, true, List.of("C++", "Linux")),

                // Non-consecutive user below 18
                new User(22, "Riya", 13, false, List.of("Scratch", "Python")),

                new User(12, "Pooja", 22, false, List.of("Angular", "RxJS")),
                new User(13, "Suman", 38, true, List.of("Java", "MySQL")),
                new User(14, "Meera", 25, true, List.of("Python", "Flask")),
                new User(15, "Arjun", 41, false, List.of("Go", "Docker")));
    }
}
