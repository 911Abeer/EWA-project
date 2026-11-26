package com.placement.model;

import java.util.Set;
import java.util.TreeSet;
import java.util.Collections;

public class Student {
    private final int id;
    private final String name;
    private final double cgpa;
    private final Set<String> skills;

    public Student(int id, String name, double cgpa, Set<String> skills) {
        this.id = id;
        this.name = name;
        this.cgpa = cgpa;
        this.skills = Collections.unmodifiableSet(new TreeSet<>(skills));
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public double getCgpa() { return cgpa; }
    public Set<String> getSkills() { return skills; }
}
