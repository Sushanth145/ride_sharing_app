package com.example.demo.controller;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.example.demo.dto.*;
import com.example.demo.service.AuthService;
@RestController @RequestMapping("/api/v1/auth") public class AuthController { private final AuthService service; public AuthController(AuthService service){this.service=service;} @PostMapping("/register") public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));} @PostMapping("/login") public AuthResponse login(@RequestBody LoginRequest request){return service.login(request);} }
