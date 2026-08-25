package com.example.demo.dto;
import com.example.demo.model.UserRole;
public record RegisterRequest(String name, String email, String password, UserRole role) { }
