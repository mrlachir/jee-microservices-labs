package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.service.StudentService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {
    @Mock
    private StudentService service;

    @InjectMocks
    private StudentController controller;

    @Test
    void saveReturnsCreatedStudent() {
        Student student = new Student();
        student.setNom("LACHGAR");
        student.setPrenom("Mohamed");
        student.setDateNaissance(LocalDate.of(1985, 9, 1));
        when(service.save(student)).thenReturn(student);

        var response = controller.save(student);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(student, response.getBody());
    }

    @Test
    void deleteReportsWhetherStudentExists() {
        when(service.delete(1)).thenReturn(true);
        when(service.delete(2)).thenReturn(false);

        assertEquals(HttpStatus.NO_CONTENT, controller.delete(1).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, controller.delete(2).getStatusCode());
    }

    @Test
    void findAllReturnsStudents() {
        List<Student> students = List.of(new Student(), new Student());
        when(service.findAll()).thenReturn(students);

        assertEquals(students, controller.findAll().getBody());
    }

    @Test
    void countReturnsTotal() {
        when(service.countStudents()).thenReturn(10L);

        assertEquals(10L, controller.countStudent().getBody());
    }

    @Test
    void findByYearReturnsGroupedCounts() {
        List<Object[]> counts = java.util.Collections.singletonList(new Object[] {1985, 2L});
        when(service.findNbrStudentByYear()).thenReturn(counts);

        assertEquals(counts, controller.findByYear().getBody());
    }
}
