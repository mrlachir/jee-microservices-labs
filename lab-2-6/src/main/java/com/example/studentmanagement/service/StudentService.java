package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Student save(Student student) {
        return repository.save(student);
    }

    @Transactional
    public boolean delete(int id) {
        return repository.findById(id).map(student -> {
            repository.delete(student);
            return true;
        }).orElse(false);
    }

    public List<Student> findAll() {
        return repository.findAll();
    }

    public long countStudents() {
        return repository.count();
    }

    public List<Object[]> findNbrStudentByYear() {
        return repository.findNbrStudentByYear();
    }
}
