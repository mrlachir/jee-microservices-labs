package ma.student;

import java.util.ArrayList;
import java.util.List;

public class Student {
    private final String name;
    private final List<Double> grades = new ArrayList<>();

    public Student(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addGrade(double grade) {
        if (!Double.isFinite(grade) || grade < 0 || grade > 20) {
            throw new IllegalArgumentException("Grade must be between 0 and 20");
        }
        grades.add(grade);
    }

    public double average() {
        return grades.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
}
