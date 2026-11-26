package com.placement.model;

import java.util.Set;
import java.util.TreeSet;
import java.util.Collections;

public class ShortlistResult {
    private final Student student;
    private final Company company;
    private final boolean eligible;
    private final Set<String> matchedSkills;

    public ShortlistResult(Student student, Company company, boolean eligible, Set<String> matchedSkills) {
        this.student = student;
        this.company = company;
        this.eligible = eligible;
        this.matchedSkills = Collections.unmodifiableSet(new TreeSet<>(matchedSkills));
    }
    public Student getStudent() { return student; }
    public Company getCompany() { return company; }
    public boolean isEligible() { return eligible; }
    public Set<String> getMatchedSkills() { return matchedSkills; }
}
