package com.learn.student.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
	
	@GetMapping("/helloadmin")
    public String helloAdmin() 
	{ return "Welcome Admin ! you are admin to managed here "; }
	
	@GetMapping("/findAdmin/{id}")
    public String findAdmin() 
	{ return "This is admin details, You required "; }
	
	//Adding save admin API
	@PostMapping("/saveinfo")
	public String saveAdmin()
	{
		System.out.println("We are saving the Admin Information");
		System.out.println("Information saved");
		return "Admin saved successfully, Now you can login into the system"; 
	}

}

