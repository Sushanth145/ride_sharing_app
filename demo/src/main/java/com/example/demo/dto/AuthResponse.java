package com.example.demo.dto;
import com.example.demo.model.UserRole;
public record AuthResponse(String token, String accountId, String name, UserRole role) { }
