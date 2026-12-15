package com.learn.student.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learn.student.dto.StudentDto;
import com.learn.student.entity.Student;
import com.learn.student.exception.StudentNotFoundException;
import com.learn.student.repository.StudentRepository;

@Service
@Transactional
public class StudentService {

    private final StudentRepository stRepository;

    public StudentService(StudentRepository repository) { this.stRepository = repository; }

    public List<StudentDto> getAllStudents() {
        return List.of(
            new StudentDto(101, "Sudip", 20, "Dalas", 21),
            new StudentDto(102, "Adarsh", 21, "Irving", 22),
            new StudentDto(103, "Prishka", 20, "Irving", 23),
            new StudentDto(104, "Abhash", 22, "Dalas", 24)
        );
    }

    public StudentDto getInfo(int studentId, String studentName) {
        return new StudentDto(studentId, studentName, 20, "Dalas", 20);
    }

    @Transactional(readOnly = true)
    public List<Student> getAllInfo() { return stRepository.findAll(Sort.by("id").ascending()); }

    @Transactional(readOnly = true)
    public Student getStudentById(Long studentId) {
        return stRepository.findById(studentId).orElseThrow(() ->
            new StudentNotFoundException("Student Not Found with Id " + studentId));
    }

    public Student addStudent(Student student) {
        student.setId(null);
        return stRepository.save(student);
    }

    public Student updateStudent(Long id, Student student) {
        Student existing = getStudentById(id);
        existing.setName(student.getName());
        existing.setCity(student.getCity());
        existing.setAge(student.getAge());
        existing.setMarks(student.getMarks());
        existing.setEmail(student.getEmail());
        return stRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        Student existing = getStudentById(id);
        stRepository.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<Student> searchStudents(String name) {
        return stRepository.findByNameContainingIgnoreCase(name,
                PageRequest.of(0, 100, Sort.by("name").ascending())).getContent();
    }

    @Transactional(readOnly = true)
    public Page<Student> getStudentsPage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        }
        return stRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()));
    }
}
