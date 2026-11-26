package com.placement.model;

import java.util.Set;
import java.util.TreeSet;
import java.util.Collections;

public class Company {
    private final int id;
    private final String name;
    private final double minimumCgpa;
    private final Set<String> requiredSkills;

    public Company(int id, String name, double minimumCgpa, Set<String> requiredSkills) {
        this.id = id;
        this.name = name;
        this.minimumCgpa = minimumCgpa;
        this.requiredSkills = Collections.unmodifiableSet(new TreeSet<>(requiredSkills));
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public double getMinimumCgpa() { return minimumCgpa; }
    public Set<String> getRequiredSkills() { return requiredSkills; }
}
