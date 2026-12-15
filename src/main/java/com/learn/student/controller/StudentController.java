package com.learn.student.controller;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.learn.student.dto.StudentDto;
import com.learn.student.dto.StudentPatchRequest;
import com.learn.student.entity.Student;
import com.learn.student.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService stService;
    public StudentController(StudentService stService) { this.stService = stService; }

    @GetMapping("/welcome")
    public String welcomeStudents() { return "Welcome Students ! You are learning Rest APIs "; }
    
    @GetMapping("/hellostudent")
    public String helloStudents() { return "Hello Students ! You are learning Rest APIs "; }

    @GetMapping("/info/{id}/{name}")
    public StudentDto getStudentInfo(@PathVariable int id, @PathVariable String name) { return stService.getInfo(id, name); }

    @GetMapping("/infoall")
    public List<StudentDto> getMultipleStudentInfo() { return stService.getAllStudents(); }

    // Legacy endpoint retained for existing classroom exercises.
    @GetMapping("/getall")
    public List<Student> getAllStudentsLegacy() { return stService.getAllInfo(); }

    // REST collection endpoint with optional pagination and name search.
    @GetMapping
    public ResponseEntity<?> getStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        if (page != null || size != null) {
            return ResponseEntity.ok(stService.getStudentsPage(page == null ? 0 : page, size == null ? 10 : size));
        }
        if (name != null && !name.isBlank()) return ResponseEntity.ok(stService.searchStudents(name));
        return ResponseEntity.ok(stService.getAllInfo());
    }

    @GetMapping({"/{id}", "/info/{id}"})
    public Student getStudentById(@PathVariable Long id) { return stService.getStudentById(id); }

    // Legacy route retained.
    @GetMapping("/search")
    public List<Student> searchLegacy(@RequestParam String name) { return stService.searchStudents(name); }

    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student saved = stService.addStudent(student);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PostMapping("/addStudent")
    public ResponseEntity<Student> addNewStudent(@Valid @RequestBody Student student) {
        Student saved = stService.addStudent(student);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        return stService.updateStudent(id, student);
    }

    @PostMapping("/updateStudent")
    public Student updateStudentLegacy(@Valid @RequestBody Student student) {
        if (student.getId() == null) throw new IllegalArgumentException("Student id is required");
        return stService.updateStudent(student.getId(), student);
    }

    @PatchMapping("/{id}")
    public Student patchStudent(@PathVariable Long id, @Valid @RequestBody StudentPatchRequest changes) {
        Student current = stService.getStudentById(id);
        if (changes.getName() != null) {
            if (changes.getName().isBlank()) throw new IllegalArgumentException("Name cannot be blank");
            current.setName(changes.getName());
        }
        if (changes.getCity() != null) {
            if (changes.getCity().isBlank()) throw new IllegalArgumentException("City cannot be blank");
            current.setCity(changes.getCity());
        }
        if (changes.getAge() != null) current.setAge(changes.getAge());
        if (changes.getEmail() != null) current.setEmail(changes.getEmail());
        if (changes.getMarks() != null) current.setMarks(changes.getMarks());
        return stService.updateStudent(id, current);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        stService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
