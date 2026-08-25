package com.example.demo.model;
import java.io.Serializable;
import java.time.Instant;
public record Account(String id, String name, String email, String passwordHash, UserRole role, Instant createdAt) implements Serializable { }
