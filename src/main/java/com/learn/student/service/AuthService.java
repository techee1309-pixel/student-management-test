package com.learn.student.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.learn.student.dto.AuthResponse;
import com.learn.student.dto.RegisterRequest;
import com.learn.student.entity.Users;
import com.learn.student.exception.UserAlreadyExistsException;
import com.learn.student.repository.UserRepository;

@Service
public class AuthService {
	
	private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {

    	if (userRepository.existsByUsername(request.getUsername())) {
    	    throw new UserAlreadyExistsException(
    	        "Username already exists"
    	    );
    	}

        if (userRepository.existsByEmail(
                request.getEmail())) {
            throw new UserAlreadyExistsException(
                "Email already exists"
            );
        }

        Users users = new Users();

        users.setUsername(request.getUsername());
        users.setEmail(request.getEmail());

        users.setPassword(
            passwordEncoder.encode(
                request.getPassword()
            )
        );

        users.setRole("USER");

        userRepository.save(users);

        return "User registered successfully";
    }
    
    /*public String login(String username, String password) {

        Authentication authentication =
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    username,
                    password
                )
            );

        return "Login successful for "
                + authentication.getName();
    }*/
    
    public AuthResponse login(String username, String password) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                username,
                                password
                        )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                "Login successful",
                token
        );
    }



}
