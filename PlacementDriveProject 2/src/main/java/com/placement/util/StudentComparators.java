package com.placement.util;

import com.placement.model.ShortlistResult;
import com.placement.model.Student;
import java.util.Comparator;

public final class StudentComparators {
    private StudentComparators() { }

    // Comparator 1: highest CGPA first; alphabetical name for a tie.
    public static final Comparator<Student> BY_CGPA =
            Comparator.comparingDouble(Student::getCgpa).reversed()
                    .thenComparing(Student::getName, String.CASE_INSENSITIVE_ORDER);

    // Comparator 2: most matched skills first; then highest CGPA.
    public static final Comparator<ShortlistResult> BY_MATCHED_SKILLS =
            Comparator.comparingInt((ShortlistResult r) -> r.getMatchedSkills().size()).reversed()
                    .thenComparing((a, b) -> Double.compare(b.getStudent().getCgpa(), a.getStudent().getCgpa()))
                    .thenComparing(r -> r.getStudent().getName(), String.CASE_INSENSITIVE_ORDER);
}
