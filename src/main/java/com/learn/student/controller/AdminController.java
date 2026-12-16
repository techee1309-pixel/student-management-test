package com.learn.student.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {
	
	@GetMapping("/helloadmin")
    public String helloAdmin() 
	{ return "Welcome Admin ! you are managed here "; }

}
