package com.learn.student.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.learn.student.entity.Student;
import com.learn.student.exception.StudentNotFoundException;
import com.learn.student.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

	@Mock private StudentRepository studentRepository;
    @InjectMocks private StudentService studentService;

    @Test
    void getStudentById_whenFound_returnsStudent() {
        Student student = student(1L, "Rahul");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertEquals("Rahul", result.getName());
        verify(studentRepository).findById(1L);
    }

    @Test
    void getStudentById_whenMissing_throwsNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(99L));
        verify(studentRepository).findById(99L);
    }

    @Test
    void addStudent_savesStudent() {
        Student input = student(null, "Amit");
        Student saved = student(5L, "Amit");
        when(studentRepository.save(input)).thenReturn(saved);

        Student result = studentService.addStudent(input);

        assertEquals(5L, result.getId());
        assertEquals("Amit", result.getName());
        verify(studentRepository).save(input);
    }

    @Test
    void updateStudent_updatesExistingRecord() {
        Student existing = student(1L, "Old Name");
        Student changes = student(null, "New Name");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(existing)).thenReturn(existing);

        Student result = studentService.updateStudent(1L, changes);

        assertEquals("New Name", result.getName());
        verify(studentRepository).save(existing);
    }

    @Test
    void deleteStudent_deletesExistingRecord() {
        Student existing = student(1L, "Rahul");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(existing);
    }

    private Student student(Long id, String name) {
        Student student = new Student();
        student.setId(id);
        student.setName(name);
        student.setAge(22);
        student.setCity("Noida");
        student.setEmail("student@example.com");
        student.setMarks(85);
        return student;
    }
}
