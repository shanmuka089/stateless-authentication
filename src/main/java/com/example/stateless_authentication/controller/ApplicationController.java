package com.example.stateless_authentication.controller;

import com.example.stateless_authentication.entities.UserDto;
import com.example.stateless_authentication.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationController
{

    @Autowired
    private UserService userService;
    
    @GetMapping("/welcome")
    public ResponseEntity<String> sayWelcome() {
        return ResponseEntity.ok("Hello World!...");
    }
    
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody UserDto userDto) {
        userService.saveUser(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully: " + userDto.getUsername());
    }
    
    @PostMapping("/signIn")
    public ResponseEntity<String> authenticateUser(@Valid @RequestBody UserDto userDto) {
        String token = userService.authenticateUser(userDto);
        return ResponseEntity.ok(token);
    }
}
