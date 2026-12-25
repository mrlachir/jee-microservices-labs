package ma.student;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StudentTest {
    @Test
    void calculatesAverage() {
        Student student = new Student("Ada");
        assertEquals(0, student.average());
        student.addGrade(12);
        student.addGrade(16);
        assertEquals(14, student.average());
    }

    @Test
    void rejectsInvalidGrades() {
        Student student = new Student("Ada");
        assertThrows(IllegalArgumentException.class, () -> student.addGrade(21));
        assertThrows(IllegalArgumentException.class, () -> student.addGrade(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Student(" "));
    }
}
