package com.learn.student.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learn.student.dto.StudentDto;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/create")
public class StudentInfoController {
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/hello")
	public String helloStudents() {
		
		return "Hello Students !";
	}
	
	@PostMapping("/add")
	public StudentDto addStudent(@RequestBody StudentDto student) {
		
		System.out.println(student.getName());
		System.out.println(student.getCity());
		
		return student;
	}
	
	@GetMapping("/learn")
	public String LearnSecurity() {
		
		return "Hello Students, We are learning security !";
	}

}
