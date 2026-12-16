package com.learn.student.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {
	
	@GetMapping("/newteacher")
    public String helloStudents() 
	{ return "Welcome Students ! New Teacher is Joined "; }
	
	@GetMapping("/getAssignedStudents")
	public String getAllStudentsAssigned() {
		
		return "Students Name";
	}
	
	@GetMapping("/viewteacher")
    public String ViewTeacher() 
	{ return "Showing Teacher Information "; }


}
